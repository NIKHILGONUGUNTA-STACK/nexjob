# NexJob — Security, Privacy, Observability & Quality Assurance
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** Core Governance & Reliability Specification

---

## 1. Security & Privacy Architecture

NexJob operates under a **Zero-Trust & Security-First** model. Because the platform stores personal career records, sensitive resumes, and connects to external websites, security controls are baked into the architecture at every boundary.

```mermaid
flowchart TD
    subgraph IngressSecurity["1. Edge & Transport Security"]
        HTTPS["TLS 1.3 Termination"]
        CORS["Strict CORS Policy"]
        WAF["Rate Limiting & IP Throttling"]
        SEC_HEADERS["Security Headers (CSP, HSTS, X-Content-Type)"]
    end

    subgraph AuthSecurity["2. Identity & Access Management (IAM)"]
        JWT["Stateless JWT Access Tokens (15 min lifespan)"]
        REFRESH["Secure HttpOnly Refresh Tokens with Rotation"]
        BCRYPT["Argon2id / BCrypt Password Hashing"]
        RBAC["Spring Security Method-Level RBAC (@PreAuthorize)"]
    end

    subgraph DataPrivacy["3. Candidate Data Isolation & Privacy"]
        TENANT["User-Scoped Database Queries (user_id filter)"]
        S3_SEC["Private Encrypted S3 Buckets (SSE-S3 / KMS)"]
        PRESIGNED["Short-Lived Presigned URLs (15 min) for Resumes"]
        GDPR["Right to Erasure (Cascading User Purge) & Data Export"]
    end

    subgraph AISecurity["4. AI & Untrusted Content Defense"]
        UNTRUST["Untrusted Document Tagging (<untrusted_content>)"]
        INJECTION["Prompt Injection Detection & Output Schema Guardrails"]
        HITL["Mandatory Human Approval for Consequential Actions"]
        LEAK["Zero Candidate Data Sent for Model Training"]
    end

    IngressSecurity --> AuthSecurity --> DataPrivacy --> AISecurity
```

---

## 2. Threat Modeling & Mitigation Matrix

| Threat / Vulnerability | Architectural Defense Mechanism |
| :--- | :--- |
| **Indirect Prompt Injection** (Malicious text in job listings instructing the AI to exfiltrate candidate data). | External text is enclosed in strict XML encapsulation tags; LLM system instructions explicitly command the model to treat content within tags as passive text; tools are strictly filtered by orchestrator permissions; output must match rigid Pydantic JSON schemas. |
| **Candidate Cross-Tenant Data Leakage** (Candidate A accessing Candidate B's resume or applications). | All database repository operations enforce strict user authorization (`WHERE candidate_id = :authenticatedCandidateId`); Spring Security `@PostAuthorize("returnObject.userId == authentication.principal.id")` protects service returns. |
| **Malicious Resume Document Exploits** (PDF malware, XXE injection in DOCX, zip bombs). | Uploaded files undergo MIME-type magic byte validation, file size limits (max 10MB), malware scanning, and isolated parsing inside sandboxed Python containers with no elevated privileges. |
| **Third-Party Crawl Blocking / IP Bans** (Aggressive ingestion triggering legal or network blocks). | Distributed token-bucket rate limiters; strict adherence to `robots.txt`; transparent User-Agent identification; exponential backoff on HTTP 429/503; prioritizing official APIs over HTML scraping. |
| **Credential & Secret Exposure** (API keys or DB passwords leaking into source control). | Zero credentials stored in code; all secrets injected via environment variables (`.env`) or AWS Secrets Manager / Parameter Store; Git pre-commit hooks (`gitleaks`) scanning for keys. |
| **Database Injection & XSS** | Spring Data JPA parameterized queries prevent SQL injection; React JSX automated context-aware escaping prevents stored and reflected XSS; strict Content Security Policy (CSP) headers applied. |

---

## 3. Observability & Telemetry Framework

A reliable, scalable platform requires deep visibility into transactions, background jobs, external source health, and AI operations.

```mermaid
graph LR
    subgraph TelemetrySources["Telemetry Sources"]
        BE["Spring Boot Core (Micrometer)"]
        PY["Python Worker (OpenTelemetry)"]
        FE["React Frontend (Sentry Error Tracking)"]
        DB["PostgreSQL (pg_stat_statements)"]
    end

    subgraph Collection["Observability Collector"]
        PROM["Prometheus Metrics Collector"]
        LOKI["Loki / CloudWatch Structured Logs"]
        TEMPO["OpenTelemetry Tracing / Jaeger"]
    end

    subgraph Dashboards["Visualization & Alerts"]
        GRAF["Grafana Dashboards<br/>- Source Ingestion Health<br/>- Ingestion Throughput & Error Rate<br/>- LLM Token Usage & Cost<br/>- API Latency (p50, p95, p99)"]
        ALERT["Alertmanager (PagerDuty / Slack alerts on failures)"]
    end

    TelemetrySources --> Collection --> Dashboards
```

### 3.1 Structured Logging Standards
All services must log in structured JSON format with standardized correlation IDs:
```json
{
  "timestamp": "2026-11-28T16:20:00.124Z",
  "level": "INFO",
  "service": "nexjob-backend",
  "traceId": "4bf92f3577b34da6a3ce929d0e0e4736",
  "spanId": "00f067aa0ba902b7",
  "userId": "c8d19760-4966-4a41-b847-73d8f1d248b1",
  "logger": "com.nexjob.service.MatchingService",
  "message": "Candidate matching completed",
  "durationMs": 42,
  "jobsEvaluated": 150,
  "recommendationsFound": 12
}
```

### 3.2 Key Operational Metrics & SLOs
- **Ingestion Pipeline**: Ingestion success rate ($> 98\%$), harvest latency per source, deduplication ratio, new jobs discovered per hour.
- **Job Freshness**: Median time since last verification for active listings ($< 48$ hours).
- **Core APIs**: API response latency (p95 $< 150$ms for catalog queries), HTTP error rate ($< 0.1\%$).
- **AI Service**: Prompt tokens and completion tokens consumed per candidate turn, model inference latency (p95 $< 2.5$s), schema validation error rate ($< 0.5\%$).

---

## 4. Comprehensive Testing Strategy

NexJob maintains software reliability through a multi-tiered test pyramid:

```mermaid
pie title Test Distribution Pyramid
    "Unit Tests (JUnit 5, Mockito, Pytest, Vitest)" : 55
    "Integration & API Tests (MockMvc, Testcontainers, WebTestClient)" : 25
    "Architecture & Contract Tests (ArchUnit, Pydantic Schema Checks)" : 10
    "End-to-End & Acceptance Tests (Playwright)" : 7
    "Security & Performance Load Tests (JMeter, OWASP ZAP)" : 3
```

1. **Unit Testing**:
   - Backend: JUnit 5, Mockito, AssertJ for business logic and state machine transitions.
   - Intelligence: Pytest for extraction parsers, deduplication algorithms, and prompt formatting.
   - Frontend: Vitest + React Testing Library for utility functions and custom hooks.
2. **Integration Testing with Testcontainers**:
   - Spring Boot integration tests spin up real PostgreSQL containers via Testcontainers to verify JPA queries, Flyway migrations, and database constraints.
3. **Architectural Guardrails**:
   - ArchUnit tests enforce package boundaries in the Java modular monolith, guaranteeing clean separation of domains.
4. **Mocked LLM Evals**:
   - Automated evaluation tests for the AI Intelligence service run against golden benchmark datasets (sample job descriptions and resumes) with deterministic mock responses to verify parsing accuracy without incurring live API costs during CI.
