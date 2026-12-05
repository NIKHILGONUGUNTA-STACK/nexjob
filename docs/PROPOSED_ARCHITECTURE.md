# NexJob — Proposed System Architecture Specification
**Document Identifier:** `docs/PROPOSED_ARCHITECTURE.md`  
**Status:** Approved Architectural Blueprint  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Classification Protocol:** Active

---

## 1. Executive Technical Overview

NexJob is engineered as an **evolutionary modular system** combining:
1. A **Java 21 / Spring Boot 3.3+ Modular Monolith** as the core transactional platform (System of Record) `[CONFIRMED REQUIREMENT]`.
2. A **Python 3.11+ / FastAPI Intelligence Service** for asynchronous job harvesting, document parsing, and agentic LLM orchestration (System of Cognition) `[CONFIRMED REQUIREMENT]`.
3. A **React 18 / TypeScript / Vite / Tailwind CSS Single Page Application** adhering strictly to official `shadcn/ui` components `[CONFIRMED REQUIREMENT]`.
4. A unified **PostgreSQL 16 Database** supporting relational ACID transactions, full-text search (`tsvector`), and high-dimensional vector similarity (`pgvector`) `[CONFIRMED REQUIREMENT]`.

```mermaid
flowchart TB
    subgraph ClientTier["Client Presentation Tier"]
        SPA["React 18 + TS + Vite SPA<br/>Strict official shadcn/ui primitives"]
    end

    subgraph CoreBackend["Core Backend Tier (Modular Monolith)"]
        direction TB
        GATEWAY["Spring Security Ingress Filter<br/>(Stateless JWT Validation & RBAC)"]
        
        subgraph SpringModules["Spring Boot 3.3 Application Modules"]
            MOD_AUTH["Auth & IAM Module"]
            MOD_CAND["Candidate Profile Module"]
            MOD_CAT["Job Catalogue & Search Module"]
            MOD_MATCH["Matching & Eligibility Module"]
            MOD_APP["Application Lifecycle Module"]
            MOD_NOTIF["Notification & Alert Module"]
            MOD_ADMIN["Admin & Governance Module"]
        end

        GATEWAY --> SpringModules
    end

    subgraph IntelligenceTier["Intelligence & Ingestion Tier (Python Worker)"]
        direction TB
        FASTAPI["FastAPI Private Gateway<br/>(X-Internal-Secret Auth Middleware)"]
        
        subgraph PythonEngines["Python Intelligence Engines"]
            ENG_CONN["Source Connectors Engine<br/>(ATS, RSS, Permitted HTML)"]
            ENG_PARSE["Document & OCR Engine<br/>(PyMuPDF, pdfplumber)"]
            ENG_GEMINI["Gemini LLM Client<br/>(Structured Pydantic Extraction)"]
            ENG_AGENT["Agentic Career Supervisor<br/>(ReAct Execution Loops & Tools)"]
        end

        FASTAPI --> PythonEngines
    end

    subgraph PersistenceTier["Data Persistence Tier"]
        DB[("PostgreSQL 16 Database<br/>- Relational Schemas<br/>- Full-Text tsvector<br/>- pgvector Embeddings")]
        OBJ[("Object Storage (S3 / MinIO)<br/>- Resumes (PDF/DOCX)<br/>- Raw Ingest Payloads (>50KB)")]
    end

    SPA <-->|HTTPS / REST (JWT)| GATEWAY
    CoreBackend <-->|Internal Private REST (X-Internal-Secret)| FASTAPI
    CoreBackend <-->|JDBC / HikariCP| DB
    IntelligenceTier <-->|SQLAlchemy / psycopg3| DB
    CoreBackend <-->|Presigned URLs| OBJ
    IntelligenceTier <-->|Direct S3 SDK| OBJ
```

---

## 2. Component Architecture Deep-Dive

### 2.1 Frontend Architecture
- **Framework & Build:** React 18 with TypeScript compiled via Vite for rapid HMR and optimized production bundles `[CONFIRMED REQUIREMENT]`.
- **UI Component Policy:** Exclusively official `shadcn/ui` primitives installed into `@/components/ui/` via official CLI `[CONFIRMED REQUIREMENT]`.
- **Styling & Design System:** Tailwind CSS utilizing CSS variables for theme tokens (Light/Dark mode) `[CONFIRMED REQUIREMENT]`.
- **Routing & Navigation:** React Router v6+ with route-level lazy loading (`React.lazy`) and `<AuthGuard>` route protection verifying JWT expiration `[CONFIRMED REQUIREMENT]`.
- **State Management:**
  - Server Cache: TanStack Query (React Query) with explicit `staleTime` governance and optimistic updates `[PROPOSED DESIGN]`.
  - Client State: Zustand for UI states (active filters, sidebar drawer toggles) `[PROPOSED DESIGN]`.
- **Forms & Validation:** `react-hook-form` paired with `@hookform/resolvers/zod` for declarative schema validation matching backend DTO constraints `[CONFIRMED REQUIREMENT]`.
- **API Client:** Axios instance with request/response interceptors managing JWT token injection and automatic 401 refresh flows `[CONFIRMED REQUIREMENT]`.

### 2.2 Core Backend Architecture (Spring Boot Modular Monolith)
The backend is structured into domain packages with strict boundary encapsulation:
- `com.nexjob.auth`: User registration, authentication, token refresh, password hashing `[CONFIRMED REQUIREMENT]`.
- `com.nexjob.candidate`: Profile management, education, experience, skills, preferences `[CONFIRMED REQUIREMENT]`.
- `com.nexjob.catalogue`: Shared job listings, faceted catalog querying, full-text search, company profiles `[CONFIRMED REQUIREMENT]`.
- `com.nexjob.matching`: Deterministic eligibility evaluation, multi-factor scoring `[CONFIRMED REQUIREMENT]`.
- `com.nexjob.application`: Saved jobs, application lifecycle state machine, interview/assessment records `[CONFIRMED REQUIREMENT]`.
- `com.nexjob.agent`: Agent task initiation, tool invocation proxy, human approval records `[CONFIRMED REQUIREMENT]`.
- `com.nexjob.notification`: Email and in-app alert generation `[CONFIRMED REQUIREMENT]`.
- `com.nexjob.admin`: Ingestion monitoring, source configuration, system telemetry `[CONFIRMED REQUIREMENT]`.

#### Backend Architectural Invariants:
1. **Strict DTO / Entity Isolation:** Controllers must **never** accept or return JPA `@Entity` classes directly. All public contracts use immutable Java records or validated DTOs (`*Request`, `*Response`) `[CONFIRMED REQUIREMENT]`.
2. **Transactional Optimization:** Mutating service methods use `@Transactional`. Read-only catalog queries use `@Transactional(readOnly = true)` to avoid Hibernate dirty-checking overhead and enable read-replica scaling `[CONFIRMED REQUIREMENT]`.
3. **Standard RFC 7807 Error Responses:** Global exception handling via `@RestControllerAdvice` emits standard `ProblemDetail` JSON objects `[CONFIRMED REQUIREMENT]`.

### 2.3 Python Intelligence & Ingestion Architecture
The Python service handles unstructured data processing and LLM reasoning:
- **Connector Framework:** Pluggable connector interface (`BaseConnector`) with concrete implementations:
  - `GreenhouseAtsConnector`, `LeverAtsConnector`, `PermittedRssConnector` `[CONFIRMED REQUIREMENT]`.
- **Structured LLM Extraction:** Google Gemini API configured with strict JSON schemas enforcing Pydantic v2 data models for skill and requirement extraction `[CONFIRMED REQUIREMENT]`.
- **Resume Extraction Engine:** PyMuPDF / pdfplumber extracting clean text and layout sections, feeding structured extraction prompts `[CONFIRMED REQUIREMENT]`.
- **Embedding Pipeline:** Generating vector representations for job listings and candidate profiles stored in PostgreSQL `pgvector` columns `[PROPOSED DESIGN]`.
- **Internal Security Boundary:** Python FastAPI exposes internal endpoints (`/internal/*`) protected by an `X-Internal-Secret` token header verified by custom middleware `[CONFIRMED REQUIREMENT]`.

---

## 3. Data Architecture & Multi-User Isolation

NexJob strictly isolates candidate-private data from shared platform data at the database and application levels `[CONFIRMED REQUIREMENT]`.

```mermaid
erDiagram
    %% Shared Platform Catalogue (Public/Shared)
    COMPANY ||--o{ JOB_SOURCE : operates
    JOB_SOURCE ||--o{ SOURCE_CONNECTOR : configures
    SOURCE_CONNECTOR ||--o{ RAW_JOB_RECORD : ingests
    RAW_JOB_RECORD ||--o| JOB : normalizes_to
    JOB ||--o{ JOB_REQUIREMENT : defines
    JOB ||--o{ JOB_SKILL : requires
    JOB ||--o{ JOB_SOURCE_MAPPING : maps

    %% Candidate Private Domain (Tenant-Isolated)
    USER ||--|| CANDIDATE_PROFILE : owns
    CANDIDATE_PROFILE ||--o{ RESUME : uploads
    RESUME ||--o{ RESUME_VERSION : versions
    CANDIDATE_PROFILE ||--o{ CANDIDATE_PREFERENCE : configures
    CANDIDATE_PROFILE ||--o{ SAVED_JOB : saves
    CANDIDATE_PROFILE ||--o{ APPLICATION : submits
    APPLICATION ||--o{ APPLICATION_STATUS_HISTORY : records
    APPLICATION ||--o{ INTERVIEW : schedules

    %% Associations
    JOB ||--o{ SAVED_JOB : targets
    JOB ||--o{ APPLICATION : targets
```

### Data Partitioning & Lifecycle Rules:
1. **Shared Platform Data:** `companies`, `job_sources`, `jobs`, `job_requirements`, `job_skills`. Read-accessible to all candidates; write-accessible only to background ingestion workers and platform administrators `[CONFIRMED REQUIREMENT]`.
2. **Candidate Private Data:** `users`, `candidate_profiles`, `resumes`, `resume_versions`, `saved_jobs`, `applications`, `interviews`. Accessible **strictly** by the authenticated user owning the record (`WHERE candidate_profile_id = :authProfileId`) `[CONFIRMED REQUIREMENT]`.
3. **Soft-Delete & Referential Safety:** Deleting a `Job` is prohibited if candidate applications reference it; listings are soft-deleted via `listing_status = ARCHIVED`. Deleting a `JobSource` never cascades to delete already verified `Job` records `[CONFIRMED REQUIREMENT]`.
4. **Audit Trail:** Security-critical modifications generate immutable entries in `audit_events` `[CONFIRMED REQUIREMENT]`.

---

## 4. Ingestion Pipeline & Deduplication Architecture

```mermaid
flowchart TD
    START["1. Scheduled Source Polling"] --> RATE{"2. Rate Limit & robots.txt Check"}
    RATE -->|Blocked / Limit Exceeded| DELAY["Backoff Delay & Reschedule"]
    RATE -->|Capacity Available| FETCH["3. Harvest Raw Records (API/RSS)"]
    FETCH --> RAW[("4. Write to raw_job_records (SHA-256 Hash)")]
    RAW --> VAL{"5. Validate Minimum Fields"}
    VAL -->|Invalid| DLQ[("Flag as DEAD_LETTER in dead_letter_records")]
    VAL -->|Valid| NORM["6. Canonical Title & Location Normalization"]
    NORM --> DEDUP{"7. Multi-Tier Deduplication"}
    
    DEDUP -->|Tier 1: Exact Key Match| UP_TIME["Update Last Verified Timestamp"]
    DEDUP -->|Tier 2: Co + Title + City Match| MAP_SRC["Create JobSourceMapping under existing Job"]
    DEDUP -->|Tier 3: Novel Posting| ENRICH["8. AI Requirement & Skill Enrichment (Gemini)"]
    
    ENRICH --> VEC["9. Vector Embedding Generation (pgvector)"]
    VEC --> PUB[("10. Insert into jobs Table (ACTIVE)")]
    PUB --> TSV["11. Update PostgreSQL tsvector Full-Text Index"]
    PUB <--> LIFE["12. Background Freshness & Expiration Monitor"]
```

---

## 5. Candidate Resume & Matching Pipeline

```mermaid
sequenceDiagram
    autonumber
    actor Candidate
    participant SPA as React Frontend
    participant BE as Spring Boot Core
    participant S3 as Object Storage
    participant PY as Python Intelligence
    participant DB as PostgreSQL (pgvector)

    Candidate->>SPA: Uploads Resume (PDF)
    SPA->>BE: POST /api/v1/resumes/upload
    BE->>BE: Validate MIME type via magic bytes (%PDF-1.) & size (<10MB)
    BE->>S3: Store binary artifact (private bucket, SSE-S3)
    BE->>PY: POST /internal/resumes/parse (storageKey, X-Internal-Secret)
    PY->>S3: Fetch binary & extract text (PyMuPDF)
    PY->>PY: Gemini Structured Extraction (Pydantic Schema)
    PY-->>BE: Return parsed JSON profile entities
    BE->>DB: Save ResumeVersion (is_verified = false)
    BE-->>SPA: Return parsed profile for review
    SPA->>Candidate: Displays Review Screen (Editable form)
    Candidate->>SPA: Edits corrections & clicks "Confirm"
    SPA->>BE: PUT /api/v1/resumes/{id}/confirm
    BE->>DB: Update CandidateProfile (is_verified = true)
    BE-->>Candidate: Profile updated; Matching initiated
```

---

## 6. Application Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> SAVED: Candidate saves listing
    SAVED --> PREPARING: Candidate starts tailoring materials
    PREPARING --> READY_TO_APPLY: Resume & answers finalized
    READY_TO_APPLY --> APPLIED: Candidate applies on official portal
    APPLIED --> ASSESSMENT: Candidate receives online test
    APPLIED --> INTERVIEW: Direct interview invitation
    ASSESSMENT --> INTERVIEW: Assessment cleared
    INTERVIEW --> OFFER: Interview rounds cleared
    INTERVIEW --> REJECTED: Candidate rejected
    ASSESSMENT --> REJECTED: Assessment failed
    APPLIED --> REJECTED: Resume screening failed
    
    SAVED --> WITHDRAWN: Candidate removes interest
    PREPARING --> WITHDRAWN
    READY_TO_APPLY --> WITHDRAWN
    APPLIED --> WITHDRAWN
    INTERVIEW --> WITHDRAWN

    OFFER --> [*]: Offer accepted
    REJECTED --> [*]
    WITHDRAWN --> [*]
```

---

## 7. AI Agent & Orchestration Architecture

```mermaid
flowchart TD
    subgraph Trigger["1. Candidate Invocation"]
        ACT["Candidate clicks 'Prepare Application'"] --> ORCH["Spring Boot Task Orchestrator"]
    end

    subgraph ContextAssembly["2. Authorized Context Retrieval"]
        ORCH --> AUTH_CHK["Verify Ownership (user_id)"]
        AUTH_CHK --> GET_CTX["Retrieve Job Requirements + Candidate Profile + Resume"]
        GET_CTX --> DELIMIT["Wrap external data in <untrusted_content> tags"]
    end

    subgraph AgentLoop["3. Python Agent Execution Loop (ReAct)"]
        DELIMIT --> AGENT["Career Supervisor Agent"]
        AGENT --> TOOL_SEL{"Select Permitted Tool"}
        TOOL_SEL -->|Skill Gap Analysis| T1["run_gap_analysis()"]
        TOOL_SEL -->|Draft Cover Letter| T2["draft_cover_letter()"]
        TOOL_SEL -->|Interview Talking Points| T3["generate_interview_questions()"]
        T1 --> AGENT
        T2 --> AGENT
        T3 --> AGENT
        AGENT --> DRAFT["Produce Structured Output (ApplicationPrepDraft)"]
    end

    subgraph HITLGate["4. Human-in-the-Loop Approval Gate"]
        DRAFT --> DB_HOLD[("Save AgentTask (AWAITING_APPROVAL)")]
        DB_HOLD --> UI_DIFF["Frontend Diff & Review Interface"]
        UI_DIFF --> USER_ACTION{"Candidate Decision"}
        USER_ACTION -->|Approve & Commit| COMMIT["Save Artifacts to Candidate Workspace"]
        USER_ACTION -->|Edit / Reject| REJECT["Modify or Discard Draft"]
    end
```

---

## 8. Deployment & Cloud Topology (AWS Target)

```mermaid
flowchart TD
    subgraph Edge["Edge & CDN"]
        R53["Route 53 DNS"]
        CF["CloudFront CDN + WAF"]
    end

    subgraph VPC["AWS Virtual Private Cloud (Multi-AZ)"]
        subgraph PublicSubnet["Public Subnets"]
            ALB["Application Load Balancer"]
        end

        subgraph PrivateSubnetApp["Private Application Subnets"]
            ECS_BE["ECS Fargate: Spring Boot Backend Cluster"]
            ECS_PY["ECS Fargate: Python Intelligence Cluster"]
        end

        subgraph PrivateSubnetData["Private Isolated Data Subnets"]
            RDS[("RDS Aurora PostgreSQL 16 (Multi-AZ + pgvector)")]
        end
    end

    subgraph CloudStorage["AWS Managed Storage & Secrets"]
        S3_APP[("S3: Encrypted Document Store")]
        SM["AWS Secrets Manager / SSM Parameter Store"]
    end

    R53 --> CF --> ALB
    ALB --> ECS_BE
    ECS_BE <-->|Private VPC / X-Internal-Secret| ECS_PY
    ECS_BE --> RDS
    ECS_PY --> RDS
    ECS_BE --> S3_APP
    ECS_PY --> S3_APP
    SM -.->|Inject Environment Variables| ECS_BE
    SM -.->|Inject Environment Variables| ECS_PY
```
