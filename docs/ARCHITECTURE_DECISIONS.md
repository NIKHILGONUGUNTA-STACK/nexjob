# NexJob — Architecture Decision Records (ADRs)
**Document Identifier:** `docs/ARCHITECTURE_DECISIONS.md`  
**Status:** Approved Architectural Blueprint  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Classification Protocol:** Active

---

## 1. Decision Classification Framework

Every architectural decision in NexJob is assigned one of the following formal classifications:
- `[CONFIRMED REQUIREMENT]`: Mandated product or engineering requirement.
- `[PROPOSED DESIGN]`: Architectural recommendation subject to technical review.
- `[OPEN QUESTION]`: Unresolved tradeoff requiring explicit engineering evaluation.
- `[FUTURE CAPABILITY]`: Intentionally deferred feature for post-MVP horizons.
- `[OUT OF SCOPE]`: Explicitly excluded from platform capabilities.

---

## 2. Master Architecture Decision Records

---

### ADR-001: Autonomous Dual-System Platform Architecture
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Conventional career sites either rely on static manual postings or reactive, on-demand AI scraping. On-demand scraping introduces severe latency, rate-limiting failures, duplicate records, and poor user experience.
- **Decision:** NexJob is decoupled into two independent systems:
  - **System A (Centralized Job Intelligence Platform):** Autonomous background ingestion engine that continuously discovers, harvests, normalizes, deduplicates, and enriches job openings into a shared catalogue.
  - **System B (Candidate-Facing Career Platform):** Multi-user web application where candidates browse the pre-existing catalogue, receive explainable match scores, track applications, and interact with the Career Agent.
- **Consequences:**
  - *Positive:* Instant search performance ($<150$ms); centralized deduplication across all sources; predictable rate governance.
  - *Tradeoff:* Requires background ingestion pipelines and continuous database storage even when user traffic is low.

---

### ADR-002: Modular Monolith in Spring Boot 3 (Java 21) for Core Backend
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Building distributed microservices prematurely introduces significant operational complexity (distributed tracing, network latency, distributed transactions, high infrastructure costs).
- **Decision:** The core backend will be built as a **Modular Monolith** using Spring Boot 3.3+ and Java 21, organized into cleanly encapsulated domain packages (`auth`, `candidate`, `catalogue`, `matching`, `application`, `notification`, `admin`).
- **Consequences:**
  - *Positive:* Strong compile-time type safety; single transactional boundary; simple Docker deployment; easy local development.
  - *Tradeoff:* Requires strict package discipline (enforced via ArchUnit tests) to prevent tangled domain dependencies.

---

### ADR-003: Dedicated Python FastAPI Service for Intelligence & Ingestion
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Document parsing (PDFs, DOCX), web scraping connectors, and LLM orchestration (Google Gemini, Pydantic v2 schemas) are significantly more mature and ergonomic in Python than Java.
- **Decision:** A separate Python 3.11+ / FastAPI service will manage source connectors, document extraction, vector embeddings, and agentic workflows, communicating with Spring Boot over private HTTP/JSON APIs.
- **Consequences:**
  - *Positive:* Access to premier Python AI/ML ecosystem; isolated failure domain for heavy browser automation and OCR tasks.
  - *Tradeoff:* Two language runtimes in the monorepo; inter-service API contracts must be maintained.

---

### ADR-004: Strict Official shadcn/ui Component Library Policy
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Mixing disparate component libraries (Material UI, Ant Design, Chakra UI, custom primitives) produces bloated bundle sizes, inconsistent UX, accessibility defects, and unmaintainable CSS overrides.
- **Decision:** All UI primitives must be installed **exclusively via the official `shadcn/ui` CLI** into `@/components/ui/`. Third-party component libraries and unofficial forks (e.g., `shadcn.io`) are strictly prohibited. Application components must compose official shadcn primitives.
- **Consequences:**
  - *Positive:* 100% design system consistency; full code ownership; accessible Radix UI primitives; lightweight Tailwind styling.
  - *Tradeoff:* When an advanced widget is missing, it must be composed from existing official primitives rather than installed as an ad-hoc npm library.

---

### ADR-005: PostgreSQL 16 with pgvector & tsvector
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** The platform requires relational transactional integrity (ACID), fast keyword full-text search, and semantic vector similarity search for job matching. Deploying separate database engines (e.g., PostgreSQL + Elasticsearch + Pinecone) adds severe operational overhead.
- **Decision:** Use PostgreSQL 16 as the single unified database engine, utilizing native `tsvector` for full-text search and the `pgvector` extension for high-dimensional vector embeddings.
- **Consequences:**
  - *Positive:* Single database to backup, index, and manage; ACID joins between transactional candidate data and vector embeddings; lower infrastructure cost.
  - *Tradeoff:* Dedicated vector engines scale better beyond tens of millions of vectors; acceptable since NexJob catalogue targets hundreds of thousands of active listings initially.

---

### ADR-006: Dual Gemini Usage Boundary
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Gemini is used in two completely distinct capacities during the project lifecycle.
- **Decision:** Formally decouple:
  1. **Antigravity Gemini:** The AI assistant inside the IDE used for technical design, code generation, and review.
  2. **NexJob Runtime Gemini:** The production LLM API called by the Python FastAPI service at runtime, with distinct API keys, billing accounts, rate limits, and latency budgets.
- **Consequences:** Prevents confusion between development tools and runtime application architecture.

---

### ADR-007: Deterministic Processing vs. LLM Responsibilities
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Over-reliance on LLMs for core logic causes non-deterministic behavior, hallucinations, security vulnerabilities, and excessive API costs.
- **Decision:** Enforce a strict architectural boundary:
  - **Deterministic Code (Java/Python):** Authentication, RBAC, CRUD, pagination, state transitions, scheduling, hard eligibility checks, cryptographic hashing.
  - **LLM Reasoning (Gemini):** Unstructured text parsing, semantic skill mapping, resume tailoring, cover letter drafting, conversational assistance.
- **Consequences:** Guaranteed predictability for business-critical operations; reduced LLM token costs.

---

### ADR-008: Mandatory Human-in-the-Loop (HITL) for Consequential Actions
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Autonomous agents submitting job applications or updating candidate profiles without human verification can hallucinate qualifications, damage candidate reputations, or violate portal terms.
- **Decision:** AI agents are strictly restricted to drafting, analyzing, and recommending. Consequential actions (submitting applications, saving parsed profile data, sending communications) require explicit, audited candidate approval.
- **Consequences:**
  - *Positive:* Zero hallucinated claims committed to candidate profiles; complete candidate control.
  - *Tradeoff:* Candidates must manually click to confirm steps, preventing fully autonomous bulk applications.

---

### ADR-009: Untrusted Data Boundaries & Prompt Injection Defense
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** External job descriptions and uploaded resumes are external inputs that may contain adversarial text designed to hijack agent execution loops (Indirect Prompt Injection).
- **Decision:** All external content must be treated as untrusted data, sanitized, enclosed in strict `<untrusted_content>` XML tags, and passed to LLMs with immutable system instructions forbidding tool execution from untrusted content. All LLM outputs must conform to rigid Pydantic JSON schemas.
- **Consequences:** Eliminates unauthorized tool execution triggered by malicious job postings.

---

### ADR-010: Deferred Distributed Message Brokers & Workflow Engines
- **Classification:** `[PROPOSED DESIGN]`
- **Status:** Approved for Initial Horizons; Subject to Review
- **Context:** Introducing Kafka, RabbitMQ, or Temporal in Phase 1 adds deployment overhead before ingestion throughput warrants it.
- **Decision:** Utilize in-process asynchronous execution (Spring `@Async` and Python `asyncio` / Celery with Redis) for initial ingestion workloads. Message brokers (RabbitMQ/SQS) and workflow engines (Temporal) are deferred until ingestion exceeds 50 concurrent sources.
- **Consequences:** Simplifies local Docker development and infrastructure maintenance in early phases.

---

### ADR-011: Interservice Secret Token Authentication
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** The Python FastAPI Intelligence Service executes privileged operations (parsing, vector generation, database writes). If left unauthenticated on internal networks, any container in the VPC could trigger tasks.
- **Decision:** All HTTP calls between Spring Boot and Python FastAPI must pass an internal secret token in the `X-Internal-Secret: ${INTERNAL_API_SECRET}` header. Custom middleware in FastAPI validates this token, returning HTTP 403 Forbidden for missing or invalid tokens.
- **Consequences:** Prevents unauthorized internal execution without the operational complexity of a full service mesh in early horizons.

---

### ADR-012: Strict DTO / Entity Isolation in Core Backend
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Direct exposure of JPA `@Entity` objects in Spring MVC REST controllers leads to lazy loading exceptions (`LazyInitializationException`), circular JSON serialization loops, and unintentional mass-assignment vulnerabilities.
- **Decision:** Controllers must strictly accept and return immutable Java records or validated DTOs (`*Request`, `*Response`). Entity-to-DTO mapping is performed within the service layer or dedicated mappers (e.g., MapStruct).
- **Consequences:** Complete control over external API contracts and zero database entity leakage.

---

### ADR-013: RFC 7807 Standardized Problem Details for HTTP APIs
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Status:** Approved
- **Context:** Ad-hoc error payloads create frontend parsing inconsistencies and complicate client-side error handling.
- **Decision:** All error responses emitted by the Spring Boot backend must adhere to the RFC 7807 (`ProblemDetail`) specification, providing consistent `type`, `title`, `status`, `detail`, and `instance` fields.
- **Consequences:** Universal, standardized error handling across the React frontend client.

---

## 3. Comprehensive Open Questions Analysis

---

### OQ-001: Automated Form-Filling Extension vs. External Destination Redirect
- **Classification:** `[OPEN QUESTION]`
- **What Needs Deciding:** Should NexJob build a browser extension / automation tool to fill application forms on external ATS portals, or exclusively prepare materials and redirect candidates to official external URLs?
- **Why It Matters:** Form-filling automation offers high user convenience but carries severe technical brittleness (frequent ATS DOM changes), maintenance overhead, and potential terms-of-service violations.
- **Available Alternatives:**
  - *Option A (Recommended for MVP):* Curate tailored materials (resume snapshot, cover letter, Q&A responses) and provide a one-click redirect to the official employer application URL.
  - *Option B (Future Consideration):* Build a companion Chrome extension that autofills fields on supported ATS platforms (Greenhouse, Lever) under candidate supervision.
  - *Option C:* Headless browser automation (Playwright) attempting full background submission.
- **Tradeoffs:** Option A is 100% compliant, legal, and robust. Option B adds convenience but requires ongoing extension maintenance. Option C risks account bans and credential handling liability.
- **Recommended Option:** **Option A for MVP (Phases 0–8)**. Revisit Option B in Phase 9 as an optional companion tool.

---

### OQ-002: Storage Strategy for Raw Harvested Job Records
- **Classification:** `[OPEN QUESTION]`
- **What Needs Deciding:** Should raw external payloads (HTML pages, JSON responses) be stored in PostgreSQL `raw_job_records` tables or offloaded directly to an S3 object storage bucket with database metadata pointers?
- **Why It Matters:** Storing full HTML pages in PostgreSQL causes rapid database bloat (table and WAL growth), impacting backup times and memory buffers.
- **Available Alternatives:**
  - *Option A:* Store small JSON API responses in PostgreSQL `JSONB` and large HTML DOM snapshots in S3 / MinIO, recording the `s3_key` in `raw_job_records`.
  - *Option B:* Store all raw payloads directly in PostgreSQL with monthly table partitioning.
- **Tradeoffs:** Option A keeps the database lean and performant; Option B simplifies the ingestion code by keeping everything in one database.
- **Recommended Option:** **Option A**. Small metadata in PostgreSQL; raw payloads $>50$KB offloaded to S3/MinIO.

---

### OQ-003: Vector Embedding Dimensions & Model Selection
- **Classification:** `[OPEN QUESTION]`
- **What Needs Deciding:** Which embedding model should be utilized for job requirement and profile semantic search (e.g., Google `text-embedding-004` [768 dims] vs. OpenAI `text-embedding-3-small` [1536 dims] vs. local open-source `all-MiniLM-L6-v2` [384 dims])?
- **Why It Matters:** Affects `pgvector` index memory consumption, API latency, operational cost, and semantic matching quality.
- **Available Alternatives:**
  - *Option A (Recommended):* Google `text-embedding-004` (768 dimensions), aligning with the Gemini ecosystem.
  - *Option B:* Local HuggingFace sentence-transformers running inside the Python service (zero external API cost, but consumes container RAM/CPU).
- **Tradeoffs:** Option A provides high retrieval quality and zero container resource burden; Option B avoids external API rate limits.
- **Recommended Option:** **Option A (Google text-embedding-004)** for consistency with Gemini runtime.
