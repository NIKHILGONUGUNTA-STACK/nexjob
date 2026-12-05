# NexJob — Master System Architecture Document
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** Core System Architecture

---

## 1. Executive Summary & Vision

**NexJob** is an enterprise-grade, agentic job intelligence and personal career management platform. Unlike conventional job boards or reactive career chatbots, NexJob operates as a **dual-system platform**:

1. **System A — Centralized Job Intelligence Platform**: A continuously running, autonomous background platform that registers authorized external job sources (company career portals, ATS endpoints, permitted APIs, RSS feeds), ingests listings, extracts structured metadata, canonicalizes and deduplicates listings, enriches them with intelligent tagging, and maintains a centralized, high-freshness job catalogue.
2. **System B — Candidate-Facing Career Platform**: A multi-user, responsive web application offering candidates comprehensive career discovery, structured resume parsing, deterministic and semantic eligibility evaluation, multi-factor job matching, full-lifecycle application management, and an AI-powered personal career agent with strict human-in-the-loop controls.

```mermaid
flowchart TB
    subgraph ExternalSources["External Recruitment Ecosystem"]
        direction TB
        S1["Company Career Sites"]
        S2["ATS Platforms (Greenhouse, Lever, etc.)"]
        S3["Public Recruitment APIs"]
        S4["Permitted RSS / Feeds"]
    end

    subgraph SystemA["System A: Centralized Job Intelligence Platform (Autonomous Background)"]
        direction TB
        SR["Source Registry & Health Monitor"]
        SCH["Ingestion Scheduler & Rate Limiter"]
        CON["Source Connectors (API / Feed / Permitted HTML)"]
        RAW[("Raw Ingestion Store")]
        EXT["Extraction & Normalization Engine"]
        DEDUP["Multi-Tier Deduplication Engine"]
        ENRICH["Job Intelligence & Enrichment Engine"]
        LIFECYCLE["Listing Lifecycle & Freshness Monitor"]
        CATALOG[("Centralized Job Catalogue (PostgreSQL + pgvector)")]
    end

    subgraph SystemB["System B: Candidate-Facing Career Platform (User-Facing)"]
        direction TB
        AUTH["Spring Security Auth & RBAC"]
        PROF["Candidate Profile & Preferences"]
        RES["Resume Ingestion & Structured Parser"]
        MATCH["Hybrid Matching & Eligibility Engine"]
        WORKSPACE["Saved Jobs & Application Lifecycle Tracker"]
        AGENT["Agentic Career Assistant (Task Orchestrator)"]
        NOTIF["Notification & Digest Engine"]
    end

    subgraph Clients["Frontend Client Layer"]
        WEB["React + TypeScript + Vite + shadcn/ui SPA"]
    end

    ExternalSources -->|Scheduled Ingestion| CON
    SR --> SCH --> CON --> RAW --> EXT --> DEDUP --> ENRICH --> CATALOG
    LIFECYCLE <--> CATALOG
    CATALOG -->|Shared Job Access| MATCH
    CATALOG -->|Marketplace Query| WEB

    WEB <-->|HTTPS / REST + JWT| AUTH
    AUTH --> PROF
    AUTH --> RES
    AUTH --> WORKSPACE
    AUTH --> AGENT
    AUTH --> NOTIF
    MATCH --> WORKSPACE
```

---

## 2. Core Architectural Principles

1. **Decoupled Job Discovery from Candidate Interaction**:
   Job discovery is **never** initiated by a user search. The central catalogue is populated and refreshed continuously in the background. Candidate queries hit this indexed, pre-normalized catalogue.
2. **Deterministic Rules for Consequential Logic; AI for Unstructured Interpretation**:
   Core database transactions, authentication, role-based access control, strict eligibility rules (e.g., minimum CGPA, visa requirements, graduation year limits), pagination, and state transitions are handled deterministically in Java (Spring Boot). LLMs (Gemini runtime API in Python) are strictly leveraged for unstructured document understanding, semantic skill mapping, structured entity extraction, and conversational synthesis.
3. **Strict Human-in-the-Loop (HITL) for Career Operations**:
   The AI Career Agent acts as an advisor, preparer, and draft assistant. Consequential actions—submitting job applications, sending messages, or committing profile alterations—require explicit, audited candidate approval.
4. **Untrusted Data Boundary**:
   External job listings, third-party URLs, and uploaded resumes are treated as **untrusted data**. They are strictly sanitized, validated, and never injected into LLM prompts without structured delimiters and prompt injection guardrails.
5. **Multi-Tenant Data Isolation**:
   Platform data (jobs, companies, normalized skills, public sources) is shared. Candidate data (profiles, resumes, notes, applications, match scores, interactions) is isolated per user with cryptographically secure authentication and tenant-scoped database queries.
6. **Separation of Antigravity AI from Runtime AI**:
   - *Antigravity Gemini*: The development-time assistant operating inside the IDE to architect, scaffold, and review code.
   - *NexJob Runtime Gemini*: The production AI service invoked by the deployed Python FastAPI intelligence backend with its own API keys, rate limits, latency budgets, and security posture.

---

## 3. High-Level System Topology

NexJob is architected as an **evolutionary modular system**: a robust **Modular Monolith** for the core business and candidate operations (Spring Boot 3 + Java 21) alongside a dedicated **Python Intelligence Service** (FastAPI + Python 3.11+) for ingestion connectors, resume parsing, and LLM orchestration.

```mermaid
graph LR
    subgraph Client["Client Tier"]
        FE["Single Page Application<br/>(React 18 + TS + Tailwind + shadcn/ui)"]
    end

    subgraph Gateway["Ingress & Core Backend"]
        BE["Spring Boot 3 (Java 21)<br/>Modular Monolith<br/>- Security & JWT Auth<br/>- Candidate Management<br/>- Job Catalogue APIs<br/>- Matching Orchestrator<br/>- Application Lifecycle Tracker"]
    end

    subgraph Intelligence["Intelligence & Ingestion Tier"]
        PY["Python 3.11+ / FastAPI<br/>- Ingestion Connectors<br/>- PDF / Document Extractors<br/>- Gemini LLM Client<br/>- Semantic Enrichment & Embeddings"]
    end

    subgraph DataTier["Data Persistence Tier"]
        PG[("PostgreSQL 16 + pgvector<br/>- Relational Schemas<br/>- JSONB Unstructured Payloads<br/>- Vector Embeddings")]
        S3[("Object Storage (S3 / Local MinIO)<br/>- Resumes (PDF/DOCX)<br/>- Raw Ingestion Artifacts")]
    end

    FE -->|REST API over HTTPS| BE
    BE -->|Internal mTLS / Private REST| PY
    BE -->|JDBC / JPA / HikariCP| PG
    PY -->|SQLAlchemy / psycopg3| PG
    BE -->|Presigned URLs / S3 SDK| S3
    PY -->|Boto3 / MinIO SDK| S3
```

### 3.1 Component Responsibilities

| Component | Technology | Primary Responsibilities | Deployment Model |
| :--- | :--- | :--- | :--- |
| **Frontend** | React 18, TypeScript, Vite, Tailwind CSS, official `shadcn/ui` | Candidate workspace, marketplace search/filter, resume review, application kanban, interactive career assistant chat, responsive UI. | Static build served via Nginx / CloudFront S3. |
| **Core Backend** | Java 21, Spring Boot 3.3+, Spring Security, Spring Data JPA | Identity & Access Management (IAM), Candidate Profile domain, Shared Catalogue domain, Application Lifecycle domain, Notification dispatch, Audit logging. | Containerized service (Docker / AWS ECS / Fargate). |
| **Intelligence Service** | Python 3.11+, FastAPI, Pydantic v2, Playwright, LangChain/LlamaIndex or raw Gemini SDK | Job source connectors, HTML/API/RSS harvesting, document parsing (pdfplumber/PyMuPDF), structured LLM extraction, vector embeddings. | Containerized worker service (Docker / AWS ECS). |
| **Primary Database** | PostgreSQL 16 + `pgvector` extension | ACID relational transactional storage, full-text indexing, vector similarity indexing (`HNSW`/`IVFFlat`) for semantic matching. | Managed PostgreSQL (AWS RDS / Aurora). |
| **Object Storage** | AWS S3 / Local MinIO | Immutable storage of uploaded resume binaries (PDF, DOCX), parsed intermediate text, and raw harvested job snapshots. | Encrypted S3 bucket with private ACLs & IAM presigned URLs. |

---

## 4. Architectural Boundaries: Core Backend vs. Python Intelligence

To balance developer velocity, type safety, enterprise maintainability, and AI ecosystem agility, NexJob splits concerns cleanly:

### 4.1 Spring Boot Core Application (System of Record)
- **Identity & Authorization**: JWT token issue, refresh, revocation, password hashing (Argon2id/BCrypt), role-based permissions (`ROLE_CANDIDATE`, `ROLE_ADMIN`, `ROLE_OPERATOR`).
- **Transactional State Machine**: Candidate profile state, resume versions, saved job state, application tracking state transitions (Saved $\rightarrow$ Preparing $\rightarrow$ Applied $\rightarrow$ Interview $\rightarrow$ Offer $\rightarrow$ etc.).
- **Catalogue Query Service**: Highly optimized, paginated, multi-filter SQL queries, faceted search, caching, and catalog API endpoints.
- **Audit Logging & Policy Enforcement**: Ensuring candidate isolation, recording consent, managing data deletion requests (GDPR/privacy compliance).
- **Outbound Notifications**: Email, webhook, or in-app notification dispatch based on state triggers.

### 4.2 Python Intelligence Service (System of Cognition & Ingestion)
- **Connector Pipeline**: Executing scheduled crawl/API pulls against approved external job sources respecting rate limits, exponential backoff, and robots.txt.
- **Document Ingestion & OCR**: Parsing resumes, cleaning text, handling multi-column layouts, and extracting semantic sections.
- **Structured LLM Extraction**: Transforming raw job descriptions into strictly validated Pydantic models (skills, requirements, compensation, location models) using Gemini with JSON schema enforcement.
- **Embedding Generation**: Producing high-dimensional semantic embeddings for job requirements and candidate profiles.
- **Interactive Agent Reasoning**: Multi-step career assistant reasoning loops (interpreting user intent, assembling authorized context, invoking specialized tools, producing structured drafts).

### 4.3 Inter-Service Communication
1. **Synchronous Direct Calls**:
   Spring Boot calls Python FastAPI over private HTTP/JSON APIs for on-demand tasks (e.g., immediate resume parsing when a candidate uploads a document, interactive career assistant chat turns).
2. **Asynchronous / Scheduled Execution**:
   Background ingestion workflows run independently on scheduled triggers within the Python worker infrastructure or orchestrated by Spring Boot schedulers, writing validated records to the shared database.

---

## 5. Architectural Scalability & Evolution Path

```mermaid
flowchart TD
    subgraph Stage1["Phase 1–6: Pragmatic Foundation"]
        M1["Spring Boot Modular Monolith + Python FastAPI Worker + Single Postgres DB"]
    end

    subgraph Stage2["Phase 7–10: High-Throughput Ingestion & Caching"]
        M2["Spring Boot Monolith + Python Cluster + Postgres + Redis (Cache/Rate-Limits) + SQS/RabbitMQ"]
    end

    subgraph Stage3["Phase 11+: Enterprise Distributed Scale"]
        M3["Candidate Service + Catalog Query Service + Distributed Temporal Workflows + OpenSearch Cluster"]
    end

    Stage1 -->|Ingestion source volume > 50 sources<br/>Cache hit ratio optimization needed| Stage2
    Stage2 -->|Catalogue > 1,000,000 active listings<br/>Concurrent users > 50,000| Stage3
```

### 5.1 Service Extraction Triggers
We **do not** begin with distributed microservices. Extraction of a module into an independent deployable service occurs **only** under documented conditions:
1. **Independent Scaling Vectors**: If job catalog read traffic outpaces candidate profile writes by $100:1$, the Job Catalogue Query module can be extracted into an independently scaled read-replica service.
2. **Failure Domain Isolation**: The Python ingestion cluster handles unreliable third-party external networks and heavy headless browser sessions; isolating it protects the transactional Spring Boot application from out-of-memory or thread-exhaustion events.
3. **Team Topology Growth**: If dedicated data engineering or ML engineering teams form, the Python intelligence service provides an independent CI/CD boundary.

---

## 6. System Verification & Architecture Fitness Functions

To ensure the architectural boundaries remain pristine throughout development:
- **ArchUnit Tests (Java)**: Automated architectural unit tests ensuring package encapsulation (e.g., candidate domain cannot access admin controllers directly, domain models never leak into API layers without DTOs).
- **Pydantic Type Guardrails (Python)**: All cross-boundary inputs and outputs are strictly typed with Pydantic v2 schemas; untyped JSON dictionaries are disallowed across public interfaces.
- **Zero Raw Scrapes to Production Database**: Ingested data must pass the multi-stage validation and deduplication pipeline before insertion into the published `jobs` table.
