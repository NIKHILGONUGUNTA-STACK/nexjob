# NexJob — Master Phased Development Roadmap (Phases 0–12)
**Document Identifier:** `docs/DEVELOPMENT_ROADMAP.md`  
**Status:** Approved Architectural Blueprint  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Classification Protocol:** Active

---

## 1. Phasing & Milestone Strategy

NexJob follows an iterative, milestone-driven delivery model divided into **13 formal phases (Phase 0 to Phase 12)**. 

### Implementation Horizons:
1. **Horizon 1 — Foundational Platform MVP (Phases 0 to 7)**:
   Delivers a fully functional dual-system platform. Autonomous background ingestion populates a shared central catalogue; candidates register, upload resumes, review extracted attributes, browse the catalogue, and receive explainable match scores and deterministic eligibility evaluations.
2. **Horizon 2 — Workspace & Agentic Career Platform (Phases 8 to 10)**:
   Delivers personal workspaces, application lifecycle Kanban tracking, the interactive AI Career Agent with human-in-the-loop application preparation, and automated notifications/digests.
3. **Horizon 3 — Enterprise Governance & Cloud Deployment (Phases 11 to 12)**:
   Adds source health telemetry, candidate analytics, automated CI/CD pipelines, security reviews, and AWS production deployment.

```mermaid
gantt
    title NexJob Phased Implementation Horizons
    dateFormat  X
    axisFormat %s

    section Horizon 1: Foundational MVP
    Phase 0: Architecture & Foundation Docs       :done, p0, 0, 1
    Phase 1: Monorepo & Scaffolding              :active, p1, after p0, 2
    Phase 2: Auth & Candidate Management         :p2, after p1, 3
    Phase 3: Centralized Job-Source Management   :p3, after p2, 4
    Phase 4: Job Ingestion & Normalization       :p4, after p3, 5
    Phase 5: Job Marketplace (Catalogue UI)      :p5, after p4, 6
    Phase 6: Resume Intelligence & Review        :p6, after p5, 7
    Phase 7: Eligibility & Intelligent Matching  :p7, after p6, 8

    section Horizon 2: Workspace & Agents
    Phase 8: Saved Jobs & Application Tracker    :p8, after p7, 9
    Phase 9: Agentic Career Assistant (HITL)     :p9, after p8, 10
    Phase 10: Automation & Digest Notifications  :p10, after p9, 11

    section Horizon 3: Enterprise & Cloud
    Phase 11: Admin Control Plane & Analytics    :p11, after p10, 12
    Phase 12: Production Hardening & AWS Deploy  :p12, after p11, 13
```

---

## 2. Phase-by-Phase Technical Specifications

---

### Phase 0 — Product & Engineering Foundation
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Establish the comprehensive architecture, domain models, component policies, security boundaries, and phased roadmap without implementing application code.
- **Business Outcome:** Unambiguous technical foundation preventing architectural misalignment, premature microservices, or ad-hoc UI primitives.
- **Scope:** Complete documentation suite, decision records (ADRs), entity relationship models, and repository instructions.
- **Frontend Work:** Documentation of strict shadcn/ui policy, design tokens, typography, and component composition patterns.
- **Backend Work:** Modular monolith package boundary design, data isolation specs, API contracts.
- **AI / Agent Work:** Agent taxonomy definition, prompt injection defense strategy, deterministic vs. LLM boundary mapping.
- **Database Work:** Conceptual domain modeling, entity definitions, indexing strategy.
- **Infrastructure Work:** Technology stack selection, Docker Compose topology planning.
- **Dependencies:** None.
- **Acceptance Criteria:** All core documentation files created; architecture validated; zero application code generated.
- **Testing Requirements:** Architectural consistency review; verification of cross-document links.
- **Deliverables:** `AGENTS.md`, `README.md`, `docs/PROJECT_VISION.md`, `docs/PRODUCT_SCOPE.md`, `docs/USER_JOURNEYS.md`, `docs/PROPOSED_ARCHITECTURE.md`, `docs/ARCHITECTURE_DECISIONS.md`, `docs/DEVELOPMENT_ROADMAP.md`, `docs/UI_COMPONENT_POLICY.md`, `docs/PHASE_0_ARCHITECTURE_REVIEW.md`.
- **Risks & Mitigation:** Risk of premature coding before alignment $\rightarrow$ Mitigated by strict Phase 0 execution restriction.
- **Definition of Done:** Documentation approved, workspace clean, ready for monorepo scaffolding in Phase 1.

---

### Phase 1 — Repository & Application Foundation
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Establish a clean, compiling monorepo with verified Docker development environment, linting pipelines, and baseline health check endpoints across all services.
- **Business Outcome:** Functional engineering workbench enabling seamless local development and automated testing.
- **Scope:** Monorepo structure (`frontend/`, `backend/`, `intelligence/`, `infrastructure/`), Git initialization, Docker Compose stack.
- **Frontend Work:** Vite + React 18 + TypeScript scaffolding; Tailwind CSS setup; official shadcn/ui CLI configuration (`components.json`); base theme setup.
- **Backend Work:** Spring Boot 3.3+ (Java 21) initialization; Spring Security baseline; Spring Data JPA; Flyway integration; Spring Actuator `/actuator/health`; interservice client calling Python with `X-Internal-Secret`.
- **AI / Agent Work:** Python 3.11+ project scaffolding with FastAPI, Pydantic v2, `X-Internal-Secret` middleware, and `/internal/health` probe endpoint.
- **Database Work:** PostgreSQL 16 container with `pgvector` extension; initial Flyway migration `V1__init_schema.sql`.
- **Infrastructure Work:** `docker-compose.yml` linking Postgres, MinIO (local S3), Spring Boot, and Python FastAPI.
- **Dependencies:** Phase 0.
- **Acceptance Criteria:** `docker compose up` brings up all services; `curl` to health endpoints returns 200 OK; automated interservice health check validates Spring-to-Python connectivity; frontend loads default layout with official shadcn button.
- **Testing Requirements:** Monorepo build tests, backend unit test baseline, frontend build validation, interservice connectivity test.
- **Deliverables:** Fully functioning monorepo codebase with working containers.
- **Risks & Mitigation:** Docker port conflicts or environment variable drift $\rightarrow$ Mitigated by clean `.env.example` and standard container ports.
- **Definition of Done:** All services build, pass health checks, and run in Docker with zero errors.

---

### Phase 2 — Authentication & Candidate Management
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Implement secure candidate registration, authentication, profile management, and document storage foundation.
- **Business Outcome:** Secure, multi-tenant candidate accounts with isolated profile ownership.
- **Scope:** Registration, login, JWT token management, refresh token rotation, password hashing, candidate profile CRUD, preferences configuration.
- **Frontend Work:** Login, Registration, and Profile settings views built using official shadcn `card`, `form`, `input`, `button`, `tabs`, and `toast`.
- **Backend Work:** Spring Security filter chain with stateless JWT validation; Argon2id/BCrypt hashing; candidate profile service; user-scoped authorization.
- **AI / Agent Work:** None.
- **Database Work:** Flyway migrations for `users`, `roles`, `candidate_profiles`, `candidate_preferences`, and profile child tables (`educations`, `experiences`, `skills`).
- **Infrastructure Work:** MinIO / S3 bucket configuration with private access policies and presigned URL generation.
- **Dependencies:** Phase 1.
- **Acceptance Criteria:** Candidate can register, receive JWT tokens, log in, view/edit their profile; refresh token rotation invalidates old tokens; unauthenticated requests receive 401; user A cannot access user B's profile.
- **Testing Requirements:** Spring Security integration tests, MockMvc auth tests, token expiration tests.
- **Deliverables:** Complete IAM and Candidate Profile module.
- **Risks & Mitigation:** JWT token leakage $\rightarrow$ Mitigated by short-lived access tokens (15m) and HttpOnly rotating refresh tokens.
- **Definition of Done:** Authentication and candidate profile management fully tested and operational.

---

### Phase 3 — Centralized Job-Source Management
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Build the platform-level job source registry, connector interfaces, and scheduling engine (System A Foundation).
- **Business Outcome:** Ability to register, configure, and monitor authorized external job feeds.
- **Scope:** Job source administration, connector configuration, crawl scheduling, domain rate limiters, robots.txt compliance.
- **Frontend Work:** Admin / Operator views for viewing configured sources and sync status using shadcn `table` and `badge`.
- **Backend Work:** Source registry services; scheduling engine; rate-limiting token bucket.
- **AI / Agent Work:** Python `BaseConnector` framework; initial production connectors: `GreenhouseAtsConnector`, `LeverAtsConnector`, `PermittedRssConnector`.
- **Database Work:** Migrations for `companies`, `job_sources`, `source_connectors`.
- **Infrastructure Work:** Periodic scheduling daemon (APScheduler / Spring `@Scheduled`).
- **Dependencies:** Phase 2.
- **Acceptance Criteria:** Operator can register a source; connector polls external endpoint, parses job listings, and stores raw payloads into `raw_job_records` respecting rate limits.
- **Testing Requirements:** WireMock tests mocking ATS responses; rate-limiter unit tests; robots.txt compliance tests.
- **Deliverables:** Working source registry and connector execution module.
- **Risks & Mitigation:** ATS API changes $\rightarrow$ Mitigated by typed Pydantic connector schemas and error capture.
- **Definition of Done:** Connectors successfully ingest live test job feeds into raw staging.

---

### Phase 4 — Job Ingestion, Normalization & Deduplication
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Build the autonomous 13-stage background ingestion pipeline to turn raw data into clean, canonical, deduplicated catalogue listings.
- **Business Outcome:** Autonomous background creation of a high-quality, shared job catalogue without duplicates.
- **Scope:** Normalization, multi-tier deduplication, structured Gemini enrichment, search indexing, lifecycle freshness monitoring, and Dead-Letter Queue (DLQ) handling.
- **Frontend Work:** Operational ingestion telemetry views.
- **Backend Work:** Job catalogue persistence; full-text search indexing (`tsvector`); lifecycle monitor probing expired listings.
- **AI / Agent Work:** Extraction pipeline parsing raw JSON/DOM; canonical title/location mapping; multi-tier deduplication (Hash $\rightarrow$ Company/Title/City $\rightarrow$ Fuzzy MinHash); Gemini structured requirement extraction; DLQ routing for unparseable records (max 3 retries).
- **Database Work:** Migrations for `jobs`, `job_requirements`, `job_skills`, `job_source_mappings`, `raw_job_records`, and `dead_letter_records`.
- **Infrastructure Work:** Periodic HTTP freshness probe jobs.
- **Dependencies:** Phase 3.
- **Acceptance Criteria:** Duplicate postings across sources resolve to a single canonical `Job` with multiple `JobSourceMapping` records; unparseable records route to DLQ; expired links marked `EXPIRED`.
- **Testing Requirements:** Deduplication test suite with synthetic duplicates; Gemini structured schema validation tests; DLQ routing tests.
- **Deliverables:** Autonomous background ingestion, deduplication, and dead-letter handling engine.
- **Risks & Mitigation:** High LLM API costs $\rightarrow$ Mitigated by deterministic deduplication before LLM enrichment; caching repeated requirements.
- **Definition of Done:** Continuous background ingestion running reliably into PostgreSQL `jobs` table.

---

### Phase 5 — Job Marketplace (Catalogue UI)
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Deliver a responsive, high-performance job marketplace allowing candidates to browse, search, and filter the central catalogue.
- **Business Outcome:** Immediate candidate value: instant job discovery with rich filtering, working without requiring a resume upload.
- **Scope:** Paginated marketplace UI, debounced keyword search, multi-faceted filtering, job details view, official application links.
- **Frontend Work:** Marketplace layout built exclusively with official shadcn `card`, `input`, `select`, `slider`, `badge`, `sheet`, `skeleton`, and `scroll-area`; filter drawer; responsive job cards; external application redirect.
- **Backend Work:** Paginated catalogue API (`GET /api/v1/jobs`) with multi-facet query builder, `@Transactional(readOnly = true)`, and PostgreSQL full-text search.
- **AI / Agent Work:** None.
- **Database Work:** GIN indices on `title_tsv` and `description_tsv`; composite indices on `(listing_status, publication_date)`.
- **Infrastructure Work:** Query caching headers.
- **Dependencies:** Phase 4.
- **Acceptance Criteria:** Marketplace loads active jobs in $<150$ms; filtering by location, remote mode, and employment type updates instantly; works for unauthenticated guests.
- **Testing Requirements:** Frontend component tests; backend search query performance tests with 5,000+ seeded records.
- **Deliverables:** Public & authenticated job marketplace.
- **Risks & Mitigation:** Slow SQL queries under high volume $\rightarrow$ Mitigated by strict pagination caps (max 50) and GIN index tuning.
- **Definition of Done:** Candidates can discover, search, and filter catalogue listings seamlessly.

---

### Phase 6 — Resume Intelligence & Candidate Review (HITL)
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Ingest candidate resumes, parse structured information via Gemini, and provide a human-in-the-loop review interface.
- **Business Outcome:** Candidates effortlessly populate profiles from existing resumes while maintaining 100% data verification.
- **Scope:** PDF/DOCX magic byte validation, text extraction, Gemini structured extraction, candidate review UI, resume version management.
- **Frontend Work:** Resume upload dropzone; side-by-side parsed data review screen with editable forms and confidence badges using shadcn `dialog`, `badge`, and `form`.
- **Backend Work:** Resume versioning APIs; secure document upload handling; endpoints to merge confirmed data into `CandidateProfile`.
- **AI / Agent Work:** PyMuPDF text extractor; Gemini prompt with strict Pydantic schema for contact info, education, experience, skills, and certifications.
- **Database Work:** Migrations for `resumes` and `resume_versions`.
- **Infrastructure Work:** S3 private bucket object lifecycle policies.
- **Dependencies:** Phase 2.
- **Acceptance Criteria:** Uploading a resume parses structured attributes; extracted data marked `is_verified = false`; candidate edits and confirms; zero unverified hallucinations committed.
- **Testing Requirements:** Golden dataset parsing benchmarks; file upload security tests (MIME-type spoofing rejection via magic bytes).
- **Deliverables:** Resume parsing and human-in-the-loop verification pipeline.
- **Risks & Mitigation:** Complex PDF multi-column formatting $\rightarrow$ Mitigated by layout-aware PyMuPDF extraction.
- **Definition of Done:** Candidates can upload resumes and confirm parsed profiles into the database.

---

### Phase 7 — Eligibility & Intelligent Matching (Completing MVP)
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Build the candidate-to-job matching and deterministic eligibility evaluation engine.
- **Business Outcome:** Delivers the core platform promise: explainable match compatibility and clear eligibility status for every opportunity.
- **Scope:** Deterministic hard-constraint eligibility checker (degree, graduation year, visa), multi-factor match scoring, match explanation generator, personalized recommendation feed.
- **Frontend Work:** Match Compatibility Badge (`88% Match`); detailed "Eligibility & Skills Breakdown" tab inside Job Details; "Recommended for You" dashboard feed.
- **Backend Work:** Matching calculation service; deterministic eligibility rule engine; recommendation query optimizer.
- **AI / Agent Work:** Semantic skill similarity mapper; natural-language explanation synthesizer for match factors.
- **Database Work:** Migrations for `match_results` and `eligibility_assessments`; `pgvector` similarity query functions.
- **Infrastructure Work:** Background pre-computation worker for candidate recommendations.
- **Dependencies:** Phase 5, Phase 6.
- **Acceptance Criteria:** Candidate sees explainable match score; eligibility correctly flags `ELIGIBLE`, `INELIGIBLE`, or `UNCERTAIN` without false ineligibility; recommendations refresh automatically.
- **Testing Requirements:** Eligibility test matrix verifying all edge cases; scoring calculation unit tests.
- **Deliverables:** Complete matching and eligibility engine (Horizon 1 MVP complete).
- **Risks & Mitigation:** Vague job requirements $\rightarrow$ Handled by explicit `UNCERTAIN` eligibility state.
- **Definition of Done:** Core MVP fully functional: jobs ingested in background, browsable, matched against confirmed profiles.

---

### Phase 8 — Saved Jobs & Personal Workspace
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Provide candidates with tools to organize opportunities, take personal notes, and track their complete application lifecycle.
- **Business Outcome:** Transforms NexJob from a job catalogue into an everyday personal career command center.
- **Scope:** Saved jobs list with priority tags, Application Kanban board, interview and assessment tracking sub-records.
- **Frontend Work:** Interactive Kanban board (Saved $\rightarrow$ Preparing $\rightarrow$ Applied $\rightarrow$ Interview $\rightarrow$ Offer) using shadcn `card`, `dialog`, and `dropdown-menu`; interview date picker.
- **Backend Work:** Application state machine enforcing valid transitions; audit logging in `application_status_history`; saved jobs CRUD.
- **AI / Agent Work:** None.
- **Database Work:** Migrations for `saved_jobs`, `applications`, `application_status_history`, `interviews`, `assessments`.
- **Infrastructure Work:** None.
- **Dependencies:** Phase 7.
- **Acceptance Criteria:** Candidates can transition applications across lifecycle stages; status changes create audit entries; external job listing expiration leaves candidate application status intact.
- **Testing Requirements:** State machine transition unit tests; optimistic UI update tests.
- **Deliverables:** Personal career workspace and application tracker.
- **Risks & Mitigation:** Stale Kanban UI $\rightarrow$ Mitigated by React Query cache invalidation on mutations.
- **Definition of Done:** Full application lifecycle tracking operational with complete status history.

---

### Phase 9 — Agentic Career Assistant (HITL Gate)
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Implement the AI Career Assistant with specialized tools for application preparation, cover letter drafting, and interview readiness under strict human approval.
- **Business Outcome:** Drastically reduces candidate application anxiety and improves submission quality.
- **Scope:** Specialized agents (`ApplicationPrepAgent`, `ResumeTailoringAgent`, `InterviewPrepAgent`); tool execution boundary; prompt injection defenses; human approval gate.
- **Frontend Work:** Interactive Career Assistant chat drawer; side-by-side proposal diff viewer with "Approve & Save" and "Reject" buttons.
- **Backend Work:** Agent task coordinator (`AgentTask`, `AgentExecution`); human approval API endpoints.
- **AI / Agent Work:** ReAct agent execution loop; tool definitions with strict Pydantic schemas; prompt injection guardrails (`<untrusted_content>`).
- **Database Work:** Migrations for `agent_tasks` and `agent_executions`.
- **Infrastructure Work:** Async task timeout handler (45s limit).
- **Dependencies:** Phase 8.
- **Acceptance Criteria:** Agent analyzes job and profile, drafts tailored cover letter and interview questions; drafts are NOT saved until candidate clicks "Approve"; all tool executions logged.
- **Testing Requirements:** Mocked agent tool execution tests; prompt injection security test suite.
- **Deliverables:** Agentic career assistant module with human approval checkpoints.
- **Risks & Mitigation:** Hallucinated claims in cover letters $\rightarrow$ Mitigated by candidate review diff viewer before commitment.
- **Definition of Done:** Candidates can request career assistance and approve generated drafts.

---

### Phase 10 — Automation & Notifications
- **Classification:** `[CONFIRMED REQUIREMENT]`
- **Objective:** Implement background notifications, status reminders, and personalized job digests.
- **Business Outcome:** Sustained candidate engagement and timely action on critical career deadlines.
- **Scope:** Scheduled email and in-app notifications for closing-soon saved jobs, upcoming interviews, and newly matched catalog additions.
- **Frontend Work:** Notification bell with unread badge and dropdown sheet; notification settings view.
- **Backend Work:** Scheduled digest generator; notification delivery service.
- **AI / Agent Work:** Digest summarization prompt.
- **Database Work:** Migrations for `notifications` and `notification_preferences`.
- **Infrastructure Work:** Email provider integration (AWS SES / SendGrid / local SMTP mock).
- **Dependencies:** Phase 9.
- **Acceptance Criteria:** Candidates receive timely notifications based on customizable preferences; digests summarize newly added relevant jobs.
- **Testing Requirements:** Digest generation unit tests; notification delivery mock tests.
- **Deliverables:** Automated notification and alert dispatch system.
- **Risks & Mitigation:** Notification spam $\rightarrow$ Mitigated by candidate-controlled frequency caps and digest batching.
- **Definition of Done:** Notifications and digests trigger reliably based on platform and candidate events.

---

### Phase 11 — Analytics & Platform Administration
- **Classification:** `[FUTURE CAPABILITY]`
- **Objective:** Build administrative observability control planes, source health monitors, and candidate career analytics.
- **Business Outcome:** Enterprise visibility into ingestion throughput, system errors, LLM costs, and candidate job-search velocity.
- **Scope:** Admin source health dashboard, ingestion error logs, LLM token monitor, candidate application funnel analytics.
- **Frontend Work:** Admin analytics dashboards using shadcn `table`, `card`, `tabs`, and data visualization charts.
- **Backend Work:** Aggregation queries for ingestion metrics; RBAC checks restricting access to `ROLE_ADMIN` and `ROLE_OPERATOR`.
- **AI / Agent Work:** None.
- **Database Work:** Aggregation views and reporting indices.
- **Infrastructure Work:** Prometheus metric endpoints and Grafana dashboard templates.
- **Dependencies:** Phase 10.
- **Acceptance Criteria:** Operators can inspect source sync status and re-trigger syncs; candidates can visualize application conversion funnel; LLM token usage tracked.
- **Testing Requirements:** Admin RBAC security tests; aggregation query performance benchmarks.
- **Deliverables:** Administration and analytics suite.
- **Risks & Mitigation:** Expensive reporting queries impacting OLTP performance $\rightarrow$ Mitigated by read-only replica queries or materialized views.
- **Definition of Done:** Operational telemetry and user analytics operational.

---

### Phase 12 — Production Hardening & Cloud Deployment
- **Classification:** `[FUTURE CAPABILITY]`
- **Objective:** Conduct security penetration testing, high-concurrency load testing, CI/CD pipeline automation, and production deployment to AWS.
- **Business Outcome:** A hardened, secure, highly available platform running in the cloud with disaster recovery.
- **Scope:** AWS ECS Fargate, Aurora RDS PostgreSQL multi-AZ, S3 bucket encryption, CloudFront CDN, GitHub Actions CI/CD.
- **Frontend Work:** Production build optimizations (bundle splitting, gzip/brotli compression).
- **Backend Work:** Connection pool tuning (HikariCP); JVM memory tuning; graceful shutdown handlers.
- **AI / Agent Work:** LLM fallback circuit breakers and rate-limit backpressure tuning.
- **Database Work:** Database backup schedules; automated failover configuration; index vacuum policies.
- **Infrastructure Work:** Terraform / CloudFormation IAC templates; GitHub Actions workflows; SSL certificates via AWS ACM.
- **Dependencies:** Phase 11.
- **Acceptance Criteria:** Zero critical vulnerabilities; sustains 500 concurrent users with p95 latency $<200$ms; automated deployments succeed via CI/CD.
- **Testing Requirements:** OWASP ZAP security scan; k6/JMeter load tests; disaster recovery failover drill.
- **Deliverables:** Production-ready, deployed NexJob platform on AWS.
- **Risks & Mitigation:** Cloud infrastructure cost overruns $\rightarrow$ Mitigated by auto-scaling policies and AWS budget alerts.
- **Definition of Done:** NexJob live in production on AWS with active monitoring.
