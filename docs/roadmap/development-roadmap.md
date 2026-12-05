# NexJob — Master Development Roadmap (Phases 0–12)
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** Strategic Engineering Roadmap

---

## 1. Roadmap Overview & Phasing Strategy

To ensure sustainable delivery, continuous verification, and maximum architectural clarity, NexJob is structured into **13 discrete phases (Phase 0 to Phase 12)**. 

### Horizon Summary:
- **Foundational MVP (Phases 0 to 7)**: Delivers a fully functional, autonomous dual-system platform. Continuous background ingestion populates a centralized job catalogue; candidates register, upload resumes, review extracted skills, browse the shared catalogue, and receive explainable match scores and eligibility assessments.
- **Enhanced Application & Agent Platform (Phases 8 to 10)**: Delivers personal workspaces, application lifecycle tracking (Kanban), the interactive Career Agent with human-in-the-loop application preparation, and automated notifications/digests.
- **Enterprise Operations & Production Hardening (Phases 11 to 12)**: Adds administrative control planes, source health telemetry, candidate analytics, automated CI/CD pipelines, and AWS production deployment.

```mermaid
gantt
    title NexJob Phased Implementation Horizons
    dateFormat  X
    axisFormat %s

    section Horizon 1: Foundational MVP
    Phase 0: Architecture & Foundation Docs       :active, p0, 0, 1
    Phase 1: Monorepo & Scaffolding              :p1, after p0, 2
    Phase 2: Auth & Candidate Management         :p2, after p1, 3
    Phase 3: Job-Source Management (Registry)    :p3, after p2, 4
    Phase 4: Job Ingestion & Normalization       :p4, after p3, 5
    Phase 5: Job Marketplace (Catalogue UI)      :p5, after p4, 6
    Phase 6: Resume Intelligence & Review        :p6, after p5, 7
    Phase 7: Eligibility & Intelligent Matching  :p7, after p6, 8

    section Horizon 2: Workspace & Agents
    Phase 8: Saved Jobs & Application Tracker    :p8, after p7, 9
    Phase 9: Agentic Career Assistant & HITL     :p9, after p8, 10
    Phase 10: Automation & Digest Notifications  :p10, after p9, 11

    section Horizon 3: Enterprise & Cloud
    Phase 11: Admin Control Plane & Analytics    :p11, after p10, 12
    Phase 12: Production Hardening & AWS Deploy  :p12, after p11, 13
```

---

## 2. Phase-by-Phase Technical Specifications

---

### Phase 0 — Product & Engineering Foundation
- **Objective**: Establish product identity, engineering principles, data models, component policies, and architecture documentation.
- **Scope**: Comprehensive system documentation, architectural design artifacts, and strict development guidelines.
- **Deliverables**: Architectural specs (`docs/architecture/*`), UI Component Policy (`docs/frontend/*`), Security & Quality plan (`docs/security/*`), Repository Governance (`AGENTS.md`, `README.md`).
- **Acceptance Criteria**: All system boundaries, data contracts, and development protocols are documented without starting application code.
- **Risks**: Architectural ambiguity leading to premature microservices or ad-hoc UI primitives. *Mitigation*: Concrete rules documented upfront.

---

### Phase 1 — Repository & Application Foundation
- **Objective**: Scaffold clean monorepo with verified build pipelines, linters, Docker environments, and baseline health endpoints.
- **Scope**:
  - `frontend/`: React 18 + TypeScript + Vite + Tailwind CSS + official `shadcn/ui` base installation (`components.json`).
  - `backend/`: Java 21 + Spring Boot 3.3+ project with Spring Security, Spring Data JPA, Flyway, and Actuator `/actuator/health`.
  - `intelligence/`: Python 3.11+ project with FastAPI, Poetry/uv/pip, Pydantic v2, and health check endpoint.
  - `infrastructure/`: `docker-compose.yml` orchestrating PostgreSQL 16 (`pgvector`), Spring Boot, Python FastAPI, and local object storage (MinIO).
- **Deliverables**: Compiling monorepo, Docker Compose stack running with all three services communicating, zero errors.
- **Acceptance Criteria**: `docker compose up` brings up all services; health endpoints return HTTP 200; frontend loads default shadcn styled layout.
- **Tests**: Monorepo build tests, backend unit tests, frontend build checks.

---

### Phase 2 — Authentication & Candidate Management
- **Objective**: Implement secure candidate registration, authentication, profile management, and document storage foundation.
- **Scope**:
  - Backend: JWT authentication (access + refresh tokens), password hashing (Argon2id/BCrypt), candidate profile CRUD endpoints, S3/MinIO presigned URL generator for secure resume uploads.
  - Frontend: Responsive Auth pages (Login, Register, Forgot Password) using official shadcn `card`, `input`, `button`, `form`, `toast`; Candidate profile management screens.
  - Database: Flyway migrations for `users`, `roles`, `candidate_profiles`, `candidate_preferences`, and profile child tables (`educations`, `experiences`, `skills`).
- **Deliverables**: End-to-end working authentication and profile management system with secure session handling.
- **Acceptance Criteria**: New users can register, log in, view/edit their profile, and receive cryptographically secure JWT tokens with tenant isolation.
- **Tests**: Spring Security test suite, MockMvc auth tests, token expiration tests.

---

### Phase 3 — Centralized Job-Source Management
- **Objective**: Create the platform-level job source registry, connector interfaces, and scheduling engine.
- **Scope**:
  - Backend: Job source administration entities (`Company`, `JobSource`, `SourceConnector`); operational scheduling engine with rate-limiting controls.
  - Python Intelligence: Initial production-ready connectors (Greenhouse Public API Connector, Lever Public API Connector, Permitted RSS Connector); `robots.txt` compliance parser.
  - Frontend: Operational management views for inspecting source status and sync metrics.
  - Database: Flyway migrations for platform source tables.
- **Deliverables**: Source management module capable of querying approved external job board APIs and storing raw payloads.
- **Acceptance Criteria**: Sources can be registered and triggered on a schedule; connector fetches external job listings into `raw_job_records` respecting rate limits.
- **Tests**: WireMock tests for ATS endpoints, rate-limiter unit tests.

---

### Phase 4 — Job Ingestion, Normalization & Deduplication
- **Objective**: Build the autonomous 13-stage background ingestion pipeline to turn raw data into clean, canonical, deduplicated catalogue listings.
- **Scope**:
  - Intelligence / Workers: Extraction pipeline parsing raw JSON/DOM; canonical normalization of titles, employment types, and locations; multi-tier deduplication engine (Exact Hash $\rightarrow$ Company/Title/Location $\rightarrow$ Fuzzy MinHash).
  - Backend: Ingestion ingestion receiver endpoints or database integration; listing lifecycle detection (active/expired).
  - Database: Schema for `jobs`, `job_requirements`, `job_skills`, `job_source_mappings`, and `raw_job_records`.
- **Deliverables**: Background pipeline that continuously ingests from connected sources and populates the central `jobs` table without duplicates.
- **Acceptance Criteria**: Crawling identical jobs across different sources results in a single canonical `Job` record with multiple `JobSourceMapping` entries.
- **Tests**: Deduplication test suite with synthetic duplicates, validation unit tests.

---

### Phase 5 — Job Marketplace (Catalogue UI)
- **Objective**: Provide candidates with a high-performance, filterable, searchable marketplace connected to the central job catalogue.
- **Scope**:
  - Backend: Optimized paginated catalog search API with multi-faceted filtering (location, work arrangement, experience level, company, publication date) and PostgreSQL full-text search (`tsvector`).
  - Frontend: Marketplace UI built strictly with official shadcn/ui components (`table`, `badge`, `sheet`, `dialog`, `skeleton`, `slider`, `command`); search bar with debounced query; filter sidebar; responsive job details view with official application redirect.
- **Deliverables**: Fully interactive, public/authenticated job marketplace displaying real ingested jobs.
- **Acceptance Criteria**: Candidate can browse, filter, search, and inspect jobs with $<200$ms API response times. Works seamlessly without a profile or resume.
- **Tests**: Frontend component tests, backend search query performance tests with 5,000+ seeded jobs.

---

### Phase 6 — Resume Intelligence & Candidate Understanding
- **Objective**: Ingest candidate resumes, parse structured information via Gemini, and provide a human-in-the-loop review interface.
- **Scope**:
  - Intelligence / Python: Resume parsing engine (PDF/DOCX extraction via PyMuPDF/pdfplumber $\rightarrow$ Gemini structured JSON schema extraction into Pydantic models).
  - Backend: Resume versioning APIs; endpoints to accept candidate corrections and merge confirmed data into `CandidateProfile`.
  - Frontend: Resume upload dropzone; side-by-side parsed data review screen with highlighted extraction confidence where candidates can inspect and correct data.
  - AI Safety: Extracted information is marked `is_verified_by_user = false` until candidate explicitly confirms.
- **Deliverables**: Working resume parsing and human verification flow.
- **Acceptance Criteria**: Uploading a PDF resume extracts contact info, education, work experience, and skills into editable form; candidate can edit and confirm; zero unconfirmed hallucinated attributes persist.
- **Tests**: Golden dataset resume parsing benchmarks, file validation tests.

---

### Phase 7 — Eligibility & Intelligent Matching (Completing MVP)
- **Objective**: Build the candidate-to-job matching and deterministic eligibility evaluation engine.
- **Scope**:
  - Backend / Intelligence: Deterministic eligibility evaluator (evaluates hard constraints: degree, graduation year, CGPA, work authorization, experience ranges); Multi-factor matching engine (skills overlap, seniority, location preference, semantic embedding similarity).
  - Explanations: Clear, structured natural language explanations of match scores and missing qualifications.
  - Frontend: "Match Compatibility" badge on Job Cards; detailed "Eligibility & Skills Breakdown" tab inside the Job Details view; Personalized Recommendations feed on Candidate Dashboard.
- **Deliverables**: Working matching and eligibility system completing the core platform MVP.
- **Acceptance Criteria**: Candidate sees accurate match scores with transparent explanations ("You have 4 of 5 required skills; missing: Docker"); eligibility correctly flags missing hard constraints.
- **Tests**: Matrix of candidate profiles vs. diverse job requirements testing all eligibility edge cases.

---

### Phase 8 — Saved Jobs & Personal Workspace
- **Objective**: Provide candidates with tools to organize opportunities, take notes, and manage their complete job application lifecycle.
- **Scope**:
  - Backend: Saved jobs CRUD; Application state machine (Saved $\rightarrow$ Preparing $\rightarrow$ Ready $\rightarrow$ Applied $\rightarrow$ Assessment $\rightarrow$ Interview $\rightarrow$ Offer $\rightarrow$ Rejected $\rightarrow$ Withdrawn); Interview & Assessment tracking sub-records.
  - Frontend: Saved Jobs list with priority tags and personal notes; Interactive Kanban Application Tracker (using shadcn cards and dialogs); Interview scheduler modal; Status timeline.
- **Deliverables**: Full personal career workspace allowing candidates to track applications from initial interest to final offer.
- **Acceptance Criteria**: Status transitions record timestamps in `application_status_history`; external job listing expiration does not alter candidate application status.
- **Tests**: State transition lifecycle tests, optimistic UI update tests.

---

### Phase 9 — Agentic Career Assistant & Human-in-the-Loop
- **Objective**: Implement the AI Career Assistant with specialized capabilities for application preparation, cover letter drafting, and interview readiness.
- **Scope**:
  - Python / AI: Specialized agents (`ApplicationPrepAgent`, `ResumeTailoringAgent`, `InterviewPrepAgent`); tool execution boundary with strict schema validation; prompt injection protection.
  - Backend: Agent task orchestrator (`AgentTask`, `AgentExecution`); human approval API.
  - Frontend: Interactive Career Assistant chat drawer; diff viewer for reviewing proposed cover letters or resume adaptations; explicit "Approve & Save" and "Reject" action buttons.
- **Deliverables**: Functional career agent assisting users with multi-step career tasks under strict candidate governance.
- **Acceptance Criteria**: Agent analyzes job and profile, drafts tailored materials; materials are NOT saved until candidate clicks "Approve"; all tool executions logged.
- **Tests**: Mocked agent execution tests, prompt injection security tests.

---

### Phase 10 — Automation & Notifications
- **Objective**: Automated background notifications, status reminders, and personalized job digests.
- **Scope**:
  - Backend: Scheduled digest engine generating daily/weekly email and in-app notifications for closing-soon saved jobs, upcoming interviews, and newly matched catalog additions.
  - Frontend: Notification center with unread badges, notification preferences settings.
  - Infrastructure: Asynchronous task queue evaluation (Redis / Spring Async).
- **Deliverables**: Automated notification and alert dispatch system.
- **Acceptance Criteria**: Candidates receive timely notifications based on customizable preferences; digests summarize newly added relevant jobs.
- **Tests**: Digest generator unit tests, notification delivery mock tests.

---

### Phase 11 — Analytics & Platform Administration
- **Objective**: Platform observability dashboards, job source operational health monitors, and candidate career analytics.
- **Scope**:
  - Backend: Administrative APIs for viewing ingestion health, source error logs, duplicate rates, and candidate funnel analytics.
  - Frontend: Admin dashboard (Source Health, Ingestion Telemetry, LLM Usage/Cost Monitor); Candidate Analytics view (Applications submitted, conversion funnel, interview velocity).
- **Deliverables**: Comprehensive administrative and candidate-facing analytics interfaces.
- **Acceptance Criteria**: Operators can inspect live source sync health and trigger manual re-syncs; candidates can visualize their application funnel.
- **Tests**: Analytics aggregation query performance tests, RBAC access tests.

---

### Phase 12 — Production Hardening & Cloud Deployment
- **Objective**: Hardening for security, high-concurrency load testing, CI/CD automation, and deployment to AWS.
- **Scope**:
  - Security: Penetration testing, OWASP ZAP scanning, final dependency audit (`snyk` / `npm audit` / `trivy`).
  - Infrastructure: AWS ECS Fargate / EKS cluster configuration, RDS Aurora PostgreSQL multi-AZ, S3 bucket encryption policies, CloudFront CDN, Route53 DNS with SSL certificates.
  - CI/CD: GitHub Actions workflows for automated linting, unit testing, Docker image building, and deployment.
  - Observability: Prometheus & Grafana or AWS CloudWatch dashboards and alert thresholds.
- **Deliverables**: Production-ready, fully deployed NexJob platform on AWS.
- **Acceptance Criteria**: Zero critical vulnerabilities; load testing sustains target concurrent user load with p95 API latency $< 200$ms; automated deployments succeed via GitHub Actions.
- **Tests**: JMeter/k6 load tests, disaster recovery failover drill.
