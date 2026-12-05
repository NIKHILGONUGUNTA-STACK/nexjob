# NexJob — Phase 0.2: Comprehensive Documentation Audit & Architecture Review
**Document Identifier:** `docs/PHASE_0_ARCHITECTURE_REVIEW.md`  
**Status:** Official Review Audit  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Reviewers:** Principal Software Architect, Enterprise Java Architect, AI Systems Architect, Senior Technical Reviewer

---

## 1. Executive Summary

This document presents a rigorous, multi-dimensional technical and product architecture audit of the **NexJob** foundation documentation suite. The audit evaluates architectural completeness, technology suitability, cross-service boundary integrity, data isolation, security postures, scalability realism, and roadmap executability.

Overall, the foundational documentation establishes a **cohesive, production-grade dual-system platform architecture**. Crucially, it successfully breaks away from the naive "on-demand scraper chatbot" anti-pattern and formalizes an autonomous background ingestion engine paired with a multi-tenant career management platform.

This review identifies **0 CRITICAL blockers**, **4 HIGH-priority architectural hardening findings**, **6 MEDIUM-priority technical refinements**, and **4 LOW-priority documentation polish items**. All findings have been cataloged with concrete remediation specifications and incorporated into the canonical architecture documentation.

---

## 2. Product Understanding Validation

The documentation was audited against the eight core product foundation axioms:

| Product Principle | Audit Assessment | Verification Status |
| :--- | :--- | :---: |
| **1. Independent Background Ingestion** | Ingestion pipeline operates autonomously via schedulers; discovery is decoupled from candidate sessions. | **VERIFIED** |
| **2. Shared Central Catalogue** | Jobs are stored centrally in a normalized, deduplicated PostgreSQL catalogue queried by all users. | **VERIFIED** |
| **3. Browsing Pre-Existing Records** | Candidates browse and search indexed listings; no real-time web crawling occurs on search. | **VERIFIED** |
| **4. Central Catalogue Matching** | Matching engine compares candidate profile attributes against existing catalogue records. | **VERIFIED** |
| **5. Private Candidate Isolation** | Multi-tenant isolation strictly separates candidate profiles, resumes, and applications from public data. | **VERIFIED** |
| **6. Decoupled Lifecycle Tracking** | External job expiration/closure never alters or rejects an active candidate application status. | **VERIFIED** |
| **7. Deterministic Rules + AI Cognition** | Deterministic Java/Python code guards transactions, state, and rules; LLMs handle unstructured text. | **VERIFIED** |
| **8. Universal Candidate Inclusivity** | Profile schemas and eligibility engines support students, freshers, experienced, and career switchers alike. | **VERIFIED** |

---

## 3. High-Level Architecture Review

```mermaid
flowchart TD
    subgraph Client["Client Presentation (SPA)"]
        SPA["React 18 + TS + Vite + shadcn/ui<br/>(React Router v6 + TanStack Query + Zustand)"]
    end

    subgraph CoreBackend["Core Backend (Spring Boot 3.3 Modular Monolith)"]
        direction TB
        SEC["Spring Security Filter Chain (Stateless JWT + RBAC)"]
        ROUTER["REST Controllers (/api/v1/*)"]
        SVC["Domain Services (Transactional Business Logic)"]
        REPO["Spring Data JPA Repositories"]
        SEC --> ROUTER --> SVC --> REPO
    end

    subgraph IntelligenceTier["Intelligence & Ingestion Tier (Python 3.11+ FastAPI)"]
        direction TB
        FASTAPI["FastAPI Private Gateway (Internal Token Auth)"]
        CONNECTORS["Source Connectors (Greenhouse, Lever, RSS)"]
        PARSERS["Document Extractors (PyMuPDF)"]
        AGENTS["Career Supervisor & Specialized Agents"]
        FASTAPI --> CONNECTORS
        FASTAPI --> PARSERS
        FASTAPI --> AGENTS
    end

    subgraph Persistence["Unified Persistence Tier"]
        PG[("PostgreSQL 16 Database<br/>- Relational Tables (ACID)<br/>- tsvector Full-Text Indices<br/>- pgvector Embeddings")]
        S3[("Encrypted S3 / MinIO Store<br/>- Resume Binaries (PDF/DOCX)<br/>- Raw Harvest Payloads (>50KB)")]
    end

    SPA <-->|HTTPS / REST + JWT| SEC
    SVC <-->|Private REST + Shared Secret (mTLS)| FASTAPI
    REPO <-->|JDBC / HikariCP| PG
    CONNECTORS -->|SQLAlchemy / psycopg3| PG
    SVC <-->|Presigned GET/PUT URLs| S3
    PARSERS <-->|Direct S3 Read SDK| S3
```

### Architectural Findings:
1. **Service Boundary Clarity:** The split between the Java Spring Boot Modular Monolith (System of Record) and the Python FastAPI worker (System of Cognition) is justified and clean.
2. **Elimination of Premature Microservices:** Retaining Spring Boot as a modular monolith prevents distributed transaction overhead, network serialization latency, and DevOps complexity during initial horizons.
3. **Internal Boundary Protection:** Communication between Spring Boot and Python must be guarded by an internal shared secret header (`X-Internal-Secret`) or mTLS to ensure the Python service cannot be called directly from public ingress.

---

## 4. Backend Review (Java 21 / Spring Boot 3.3+)

### 4.1 Modularity & Package Boundaries
The backend modular monolith organizes code into cohesive domain packages:
- `com.nexjob.auth`
- `com.nexjob.candidate`
- `com.nexjob.catalogue`
- `com.nexjob.matching`
- `com.nexjob.application`
- `com.nexjob.agent`
- `com.nexjob.notification`
- `com.nexjob.admin`

### 4.2 Controller, Service & Repository Discipline
- **Strict DTO / Entity Separation:** Controllers must **never** accept or return JPA `@Entity` classes directly. All public contracts must use immutable Java records or validated DTOs (`*Request`, `*Response`). This prevents lazy-initialization exceptions (`LazyInitializationException`), circular JSON serialization, and unintentional mass-assignment vulnerabilities.
- **Transactional Integrity:** Service methods mutating state must be annotated with `@Transactional`. Read-only queries must use `@Transactional(readOnly = true)` to enable database read-replica routing and disable dirty checking overhead in Hibernate.
- **Global Error Handling:** All API exceptions must be caught by a centralized `@RestControllerAdvice` emitting standard RFC 7807 (`ProblemDetail`) payloads.

---

## 5. Frontend Review (React 18 / TypeScript / Vite / shadcn/ui)

### 5.1 Routing, Authentication & Error Boundaries
- **Routing Architecture:** React Router v6+ with nested layouts and route-level code splitting (`React.lazy`). Protected routes must be guarded by an `<AuthGuard>` component verifying token presence and non-expiration.
- **Server Cache & Synchronization:** TanStack Query (React Query) manages all asynchronous server state with defined `staleTime` (e.g., 5 minutes for job catalogue queries, 0 seconds for active applications) and optimistic mutations for Kanban drag-and-drop.
- **Form Handling & Validation:** Form states must be managed using `react-hook-form` paired with `@hookform/resolvers/zod` for declarative schema validation matching backend constraints.
- **Accessibility (a11y):** Radix UI primitives underlying shadcn/ui guarantee WAI-ARIA compliance, keyboard focus trapping in dialogs/sheets, and screen reader announcements.

---

## 6. Python Intelligence & Ingestion Review

### 6.1 Avoiding Domain Logic Duplication
- **Principle of Non-Duplication:** Python must **not** duplicate business rules present in Spring Boot (e.g., application status transitions, user permissions, or hard eligibility criteria).
- **Core Python Responsibilities:**
  1. Executing external HTTP/RSS/API pulls respecting rate limits.
  2. PDF/DOCX text extraction using layout-aware PyMuPDF.
  3. Structured JSON extraction via Google Gemini API with Pydantic v2 schemas.
  4. Generating vector embeddings for text chunks.
  5. Coordinating interactive ReAct agent reasoning loops during career assistance sessions.

---

## 7. Job Ingestion Architecture Review

```mermaid
flowchart LR
    S_REG["Source Registry"] --> S_SCHED["Scheduler (Cron)"]
    S_SCHED --> S_RATE{"Rate Limiter & robots.txt"}
    S_RATE -->|OK| S_FETCH["Connector Fetch"]
    S_FETCH --> S_RAW[("raw_job_records (SHA-256)")]
    S_RAW --> S_VAL{"Validation"}
    S_VAL -->|Valid| S_NORM["Normalization"]
    S_NORM --> S_DEDUP{"Deduplication"}
    S_DEDUP -->|Unique| S_ENRICH["Gemini Structured Enrichment"]
    S_ENRICH --> S_VEC["Vector Embedding"]
    S_VEC --> S_CAT[("jobs Catalogue (ACTIVE)")]
    S_VAL -->|Invalid| S_DLQ[("Dead-Letter Records")]
    S_DEDUP -->|Duplicate| S_MAP["JobSourceMapping"]
```

### 7.1 Idempotency & Failure Resilience
- **Raw Idempotency:** The SHA-256 hash of the raw payload (`content_hash`) prevents duplicate ingestion of unchanged external postings. If the hash matches an existing record from the same source within 24 hours, the record is skipped, updating only `last_verified_at`.
- **Dead-Letter Queue (DLQ) Handling:** If a harvested record fails schema validation or Gemini structured extraction after 3 retries with exponential backoff, it is routed to a `dead_letter_records` table with the stack trace for operator review, preventing pipeline stalls.

---

## 8. Database Architecture Review (PostgreSQL 16 + pgvector)

### 8.1 Partitioning & Soft Deletes
- **Platform Data vs. Candidate Data Isolation:** All candidate domain queries must be parameterized with `WHERE candidate_profile_id = :authProfileId`.
- **Referential Integrity & Cascades:**
  - Deleting a `JobSource` must **never** delete published `Job` listings; it merely detaches source mappings.
  - Deleting a `Job` record is prohibited if candidate applications or saved jobs reference it; listings are soft-deleted via `listing_status = ARCHIVED`.
  - Deleting a `User` cascades to delete their private profile, saved jobs, and applications (GDPR Right to Erasure).
- **Indexing Strategy:**
  - Full-Text Search: GIN index on `title_tsv` and `description_tsv`.
  - Vector Similarity: HNSW index on `embedding` using `vector_cosine_ops` (`m = 16`, `ef_construction = 64`).
  - High-Volume Filtering: Composite B-tree index on `(listing_status, publication_date DESC)`.

---

## 9. AI & Agentic Architecture Review

### 9.1 Orchestration Taxonomy Discipline

| Component | Responsibility in NexJob | Misuse to Avoid |
| :--- | :--- | :--- |
| **LLM** | Raw language completion and structured JSON generation (Gemini 1.5). | Do not use for database CRUD, sorting, or math. |
| **Tool** | Strictly typed deterministic function with Pydantic schema (e.g., `get_job_details`). | Never grant tools raw SQL access or unconstrained shell permissions. |
| **Agent** | Controlled ReAct execution loop solving a bounded multi-step goal. | Do not use an autonomous agent where a deterministic pipeline suffices. |
| **Workflow** | Code-governed DAG of sequential/parallel steps (e.g., Ingestion Pipeline). | Do not allow LLMs to decide the sequence of ingestion pipeline stages. |
| **HITL Gate** | Mandatory pause requiring authenticated candidate click to commit actions. | Never auto-submit applications or alter profiles without approval. |

---

## 10. Security Architecture Review

1. **Indirect Prompt Injection Defense:** External job listings and resumes are strictly enclosed in `<untrusted_content>` tags. System instructions command the LLM to ignore instructions inside these tags. Output schemas enforce rigid Pydantic structures.
2. **Private Document Storage:** Resume binaries in S3 are protected with private ACLs and server-side encryption (SSE-S3 / KMS). Access is granted exclusively via 15-minute presigned URLs generated by Spring Boot.
3. **MIME-Type Magic Byte Validation:** File uploads verify actual file header bytes (e.g., `%PDF-1.` for PDF) rather than trusting client-provided file extensions.

---

## 11. Scalability & Reliability Review

- **Stateless Core Application:** The Spring Boot backend maintains zero in-memory session state; horizontal scaling behind an Application Load Balancer requires no session replication.
- **HikariCP Connection Pool Governance:** Sized appropriately (default pool size: 20–30 connections per container) to prevent database connection exhaustion during concurrent worker activity.
- **LLM Rate-Limit Backpressure:** The Python intelligence service applies token-bucket throttling and exponential backoff with jitter on Gemini HTTP 429 responses.

---

## 12. Technology Evaluation & Complexity Justification

| Technology | Role | Justification | Horizon |
| :--- | :--- | :--- | :---: |
| **Java 21 / Spring Boot 3.3** | Core Backend Monolith | Type safety, enterprise transaction support, robust IAM, long-term maintainability. | Phase 1 (MVP) |
| **React 18 / TypeScript / Vite** | Frontend SPA | High performance, rapid developer experience, strong static typing. | Phase 1 (MVP) |
| **official shadcn/ui** | UI Primitives | Accessible, zero-runtime CSS-in-JS, complete code ownership in `@/components/ui/`. | Phase 1 (MVP) |
| **Python 3.11+ / FastAPI** | Intelligence & Ingestion | Premier document parsing (PyMuPDF) and Gemini SDK integration; isolated failure domain. | Phase 1 (MVP) |
| **PostgreSQL 16 + pgvector** | Unified Database | Single engine for ACID relational transactions, text search (`tsvector`), and vectors. | Phase 1 (MVP) |
| **Redis** | Cache & Rate Limiting | **Deferred until Phase 4/10**; in-memory token bucket suffices for initial sources. | Post-MVP |
| **RabbitMQ / Kafka** | Asynchronous Broker | **Deferred until Horizon 3**; Spring `@Async` and Python `asyncio` suffice for MVP volume. | Long-Term |
| **Temporal** | Workflow Orchestration | **Deferred until Horizon 3**; explicit state machines in PostgreSQL provide sufficient auditability. | Long-Term |

---

## 13. Roadmap Review (Phases 0–12)

The 13-phase roadmap is logically sound and structurally complete:
- **Phase Ordering Verification:** Phase 5 (Marketplace UI) correctly depends on Phase 4 (Ingestion/Deduplication), **not** on Phase 6 (Resume Review). Candidates can search the catalogue without uploading a resume.
- **MVP Scope Delineation:** Phases 0 to 7 deliver the complete core platform MVP: autonomous ingestion $\rightarrow$ shared catalogue $\rightarrow$ marketplace browsing $\rightarrow$ resume review $\rightarrow$ explainable matching and deterministic eligibility.

---

## 14. Documentation Inconsistencies & Findings Matrix

| Finding ID | Classification | Document | Problem | Architectural Consequence | Recommended Correction |
| :---: | :---: | :--- | :--- | :--- | :--- |
| **F-01** | **HIGH** | `docs/PROPOSED_ARCHITECTURE.md` | Interservice communication between Spring Boot and Python FastAPI lacked explicit authentication specification. | If deployed in a shared VPC, unauthorized services could call the Python worker directly. | Formalize `X-Internal-Secret` header validation in FastAPI middleware for all `/internal/*` routes. |
| **F-02** | **HIGH** | `docs/PROPOSED_ARCHITECTURE.md` | API contracts did not explicitly mandate DTO vs. Entity separation. | Risk of developers returning JPA entities, causing lazy-load errors and sensitive data leakage. | Mandate that all REST controllers strictly accept and return immutable DTOs/records. |
| **F-03** | **HIGH** | `docs/DEVELOPMENT_ROADMAP.md` | Ingestion failure handling lacked explicit Dead-Letter Queue (DLQ) specification in Phase 4. | Unparseable or corrupt external job feeds could stall pipeline execution. | Add `dead_letter_records` table and max retry threshold (3 retries) to Phase 4 deliverables. |
| **F-04** | **HIGH** | `docs/UI_COMPONENT_POLICY.md` | Form validation library was not explicitly paired with shadcn `Form` primitives. | Inconsistent form state handling across frontend components. | Explicitly specify `react-hook-form` + `zod` as the mandated form validation standard. |
| **F-05** | **MEDIUM** | `docs/PRODUCT_SCOPE.md` | Foreign key deletion behavior on `Job` records with existing candidate applications was not defined. | Deleting a job listing could cascade and destroy candidate application records. | Enforce soft-deletion (`listing_status = ARCHIVED`) and `ON DELETE RESTRICT` for jobs referenced in applications. |
| **F-06** | **MEDIUM** | `docs/USER_JOURNEYS.md` | Journey 2 did not explicitly document magic-byte validation for resume uploads. | Attackers could bypass file extension checks and upload malicious binaries. | Specify MIME-type magic byte validation (`%PDF-1.`) in Journey 2 step sequence. |
| **F-07** | **MEDIUM** | `docs/ARCHITECTURE_DECISIONS.md` | Interservice authentication was not captured in an ADR. | Architecture decision gap regarding micro-boundary security. | Add ADR-011: Interservice Secret Token Authentication. |
| **F-08** | **MEDIUM** | `docs/PROPOSED_ARCHITECTURE.md` | Global error response format did not reference RFC 7807 (`ProblemDetail`). | Risk of inconsistent error JSON payloads across endpoints. | Standardize on RFC 7807 Problem Details for all HTTP 4xx/5xx responses. |
| **F-09** | **MEDIUM** | `docs/DEVELOPMENT_ROADMAP.md` | Phase 1 testing requirements did not explicitly include interservice health check verification. | Docker Compose stack might build without verifying Spring-to-Python connectivity. | Add automated health check integration test across both services to Phase 1. |
| **F-10** | **MEDIUM** | `docs/PROPOSED_ARCHITECTURE.md` | Read-only transactional optimization was not explicitly documented for catalogue queries. | Unnecessary dirty-checking overhead on high-throughput catalog browsing queries. | Document `@Transactional(readOnly = true)` for all catalogue read operations. |
| **F-11** | **LOW** | `docs/PROJECT_VISION.md` | Missing explicit mention of international candidate support in non-exclusion principles. | Ambiguity regarding international currency and location handling. | Add explicit global geographic and currency polymorphism to Vision document. |
| **F-12** | **LOW** | `docs/UI_COMPONENT_POLICY.md` | Lack of code snippet demonstrating `react-hook-form` + `zod` with shadcn `Form`. | Developers might write ad-hoc form wrappers. | Add concrete code example for Form + Zod composition. |
| **F-13** | **LOW** | `docs/DEVELOPMENT_ROADMAP.md` | Phase 2 definition of done did not explicitly mention token refresh rotation. | Risk of non-rotating refresh tokens lingering in sessions. | Add refresh token rotation to Phase 2 acceptance criteria. |
| **F-14** | **LOW** | `README.md` | Documentation index did not list this new architecture audit report. | Developers might miss the audit review findings. | Update master README with link to `docs/PHASE_0_ARCHITECTURE_REVIEW.md`. |

---

## 15. Missing Architectural Decisions (Now Formalized)

To resolve the identified findings, the following architectural decisions are established:
1. **ADR-011: Interservice Secret Token Authentication (`[CONFIRMED REQUIREMENT]`):** Spring Boot communicates with Python FastAPI using an internal HTTP header (`X-Internal-Secret: ${INTERNAL_API_SECRET}`) verified by FastAPI middleware.
2. **ADR-012: Strict DTO / Entity Isolation (`[CONFIRMED REQUIREMENT]`):** REST controllers must never accept or return JPA entities; all public interfaces use validated DTOs/records.
3. **ADR-013: RFC 7807 Standard Problem Details (`[CONFIRMED REQUIREMENT]`):** All API error responses conform to the RFC 7807 specification.

---

## 16. Critical Risks & Mitigation Matrix

| Identified Risk | Severity | Mitigation Strategy |
| :--- | :---: | :--- |
| **ATS DOM Changes Breaking Connectors** | HIGH | Prioritize official public APIs and structured RSS feeds. Wrap HTML extractors in typed Pydantic models with automated health alerts on extraction drops. |
| **LLM Rate Limits During Bulk Ingestion** | HIGH | Execute multi-tier deterministic deduplication *before* LLM enrichment. Enforce token-bucket throttling and exponential backoff on Gemini API calls. |
| **Candidate Cross-Tenant Data Leakage** | HIGH | Enforce user-scoped repository queries (`WHERE candidate_profile_id = :authProfileId`) and Spring Security method-level `@PreAuthorize` / `@PostAuthorize`. |
| **Ad-Hoc UI Component Bleed** | MEDIUM | Enforce `docs/UI_COMPONENT_POLICY.md` with pre-commit linters and PR review guardrails forbidding non-shadcn primitives. |

---

## 17. Recommended Corrections

1. **Update `docs/PROPOSED_ARCHITECTURE.md`**: Add interservice authentication (`X-Internal-Secret`), strict DTO/Entity rules, RFC 7807 error formats, and read-only transaction optimizations.
2. **Update `docs/ARCHITECTURE_DECISIONS.md`**: Codify ADR-011, ADR-012, and ADR-013.
3. **Update `docs/DEVELOPMENT_ROADMAP.md`**: Add Dead-Letter Queue handling to Phase 4; update Phase 1 and Phase 2 acceptance criteria.
4. **Update `docs/UI_COMPONENT_POLICY.md`**: Add `react-hook-form` + `zod` standard and code example.
5. **Update `README.md` and `AGENTS.md`**: Cross-reference the new audit report and newly codified ADRs.

---

## 18. Final Readiness Assessment

Following this comprehensive audit, **NexJob is technically sound, architecturally justified, and 100% ready to enter Phase 1 (Repository and Application Foundation)** once the documented corrections are applied. 

There are **zero architectural blockers** preventing the initialization of the monorepo, Docker Compose environment, and baseline services.
