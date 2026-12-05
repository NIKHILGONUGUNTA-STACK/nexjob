# NexJob — Product Scope & Feature Boundaries
**Document Identifier:** `docs/PRODUCT_SCOPE.md`  
**Status:** Approved Architectural Blueprint  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Classification Protocol:** Active

---

## 1. Scope Governance Framework

This document defines the functional boundaries of **NexJob**, detailing System A (Centralized Job Intelligence Platform) and System B (Candidate-Facing Career Platform), while explicitly demarcating MVP, Subsequent Releases, Future Capabilities, and Out-of-Scope boundaries.

---

## 2. System A: Centralized Job Intelligence Platform

System A operates continuously in the background, autonomous from user sessions `[CONFIRMED REQUIREMENT]`.

### 2.1 Job Source Discovery & Management
- **Source Registry:** Centralized configuration of approved external job sources (`Company`, `JobSource`, `SourceConnector`) `[CONFIRMED REQUIREMENT]`.
- **Supported Source Types (Phase-Gated):**
  - Tier 1: Public ATS endpoints (Greenhouse, Lever, SmartRecruiters) `[CONFIRMED REQUIREMENT]` (MVP).
  - Tier 2: Corporate RSS feeds and structured XML job feeds `[CONFIRMED REQUIREMENT]` (MVP).
  - Tier 3: Permitted company career websites via HTML extraction adhering strictly to `robots.txt` `[PROPOSED DESIGN]` (Phase 4).
  - Tier 4: Headless browser extraction (Playwright) for JavaScript-rendered sites where permitted `[PROPOSED DESIGN]` (Subsequent Release).
- **Compliance & Rate Governance:**
  - Token-bucket domain rate limiters to prevent IP blocks `[CONFIRMED REQUIREMENT]`.
  - Automated `robots.txt` inspection and crawl-delay enforcement `[CONFIRMED REQUIREMENT]`.
  - Transparent User-Agent headers disclosing bot identity and contact URL `[CONFIRMED REQUIREMENT]`.
- **Source Telemetry:** Tracking `last_successful_sync`, `consecutive_failures`, `http_status_codes`, and source health states (`HEALTHY`, `DEGRADED`, `FAILING`, `PAUSED`) `[CONFIRMED REQUIREMENT]`.

### 2.2 Ingestion & Processing Pipeline
- **Scheduled Ingestion:** Cron-based or adaptive interval triggers per source `[CONFIRMED REQUIREMENT]`.
- **Raw Staging Layer:** Immutable `raw_job_records` preserving raw JSON/HTML payloads with SHA-256 hashes for replayability and auditability `[CONFIRMED REQUIREMENT]`.
- **Canonical Normalization:** Standardizing job titles, employment types (`FULL_TIME`, `PART_TIME`, `CONTRACT`, `INTERNSHIP`, `TEMPORARY`), locations, ISO country codes, and remote work arrangements (`REMOTE`, `HYBRID`, `ON_SITE`) `[CONFIRMED REQUIREMENT]`.
- **Multi-Tier Deduplication:**
  - Level 1: Exact source ID and URL hash matching `[CONFIRMED REQUIREMENT]`.
  - Level 2: Company ID + normalized title + geographic city matching `[CONFIRMED REQUIREMENT]`.
  - Level 3: Fuzzy description similarity clustering (MinHash / cosine vector similarity) `[PROPOSED DESIGN]`.
- **Job Enrichment:** Extracting required vs. preferred qualifications, minimum/maximum experience years, degree requirements, and salary intervals using Gemini structured output `[CONFIRMED REQUIREMENT]`.
- **Listing Lifecycle Monitoring:** Periodic HTTP probes detecting closed listings, 404s, and expired deadlines `[CONFIRMED REQUIREMENT]`.

---

## 3. System B: Candidate-Facing Career Platform

### 3.1 Authentication & Candidate Management
- **Registration & IAM:** Email/password registration, Argon2id/BCrypt hashing, stateless JWT access tokens, HttpOnly refresh tokens `[CONFIRMED REQUIREMENT]`.
- **Candidate Profile:** Polymorphic profile capturing education, work experience, projects, skills, certifications, and career stage `[CONFIRMED REQUIREMENT]`.
- **Employment Preferences:** Target job titles, locations, minimum compensation, work arrangements, and relocation readiness `[CONFIRMED REQUIREMENT]`.

### 3.2 Resume Intelligence & Structured Review
- **Document Ingestion:** Secure PDF and DOCX parsing with magic-byte validation and size caps (10MB) `[CONFIRMED REQUIREMENT]`.
- **Structured Extraction:** Gemini-powered extraction of profile attributes into validated Pydantic schemas `[CONFIRMED REQUIREMENT]`.
- **Candidate Review Checkpoint (Mandatory):** Extracted data is flagged as unverified (`is_verified_by_user = false`) until the candidate inspects, corrects, and confirms `[CONFIRMED REQUIREMENT]`.
- **Multi-Version Management:** Storing multiple resume versions (e.g., "Fullstack Resume", "DevOps Resume") `[CONFIRMED REQUIREMENT]`.

### 3.3 Centralized Job Marketplace
- **Public & Authenticated Browsing:** Marketplace can be searched and filtered without requiring a resume or completed profile `[CONFIRMED REQUIREMENT]`.
- **Search & Filtering:** Multi-faceted filtering on keyword, company, location, work arrangement, employment type, experience range, and freshness `[CONFIRMED REQUIREMENT]`.
- **Job Details View:** Complete canonical description, clean requirements list, extracted skills, company profile, and official external application link `[CONFIRMED REQUIREMENT]`.
- **Listing Freshness Indicator:** Displaying `first_discovered_at` and `last_verified_at` timestamps `[CONFIRMED REQUIREMENT]`.

### 3.4 Personalized Matching & Eligibility Evaluation
- **Decoupled Architecture:** Matching compares candidate profiles against the existing central catalogue without external crawling `[CONFIRMED REQUIREMENT]`.
- **Deterministic Eligibility:** Evaluating hard constraints (degrees, graduation years, work authorizations) into three distinct states:
  - `ELIGIBLE`: Candidate satisfies all hard criteria `[CONFIRMED REQUIREMENT]`.
  - `INELIGIBLE`: Candidate explicitly violates one or more hard constraints `[CONFIRMED REQUIREMENT]`.
  - `UNCERTAIN`: Listing or candidate profile lacks information to evaluate constraint. **Crucial:** Missing data must never default to ineligible `[CONFIRMED REQUIREMENT]`.
- **Explainable Match Scoring:** Multi-factor scoring (skills overlap, experience alignment, preference fit) accompanied by transparent natural-language explanations `[CONFIRMED REQUIREMENT]`.
- **No Probability Claims:** Match scores represent degree of alignment with stated criteria, never probability of hire `[CONFIRMED REQUIREMENT]`.

### 3.5 Saved Jobs & Application Lifecycle Management
- **Saved Jobs:** Priority marking (`LOW`, `MEDIUM`, `HIGH`), deadlines, and personal candidate notes `[CONFIRMED REQUIREMENT]`.
- **Application Kanban State Machine:** Full lifecycle tracking across defined states:
  - `SAVED` $\rightarrow$ `PREPARING` $\rightarrow$ `READY_TO_APPLY` $\rightarrow$ `APPLIED` $\rightarrow$ `ASSESSMENT` $\rightarrow$ `INTERVIEW` $\rightarrow$ `OFFER` $\rightarrow$ `REJECTED` / `WITHDRAWN` `[CONFIRMED REQUIREMENT]`.
- **Lifecycle Decoupling Invariant:** An external job listing becoming `EXPIRED` or `CLOSED` **never** changes an active candidate application status `[CONFIRMED REQUIREMENT]`.
- **Sub-Records:** Tracking interview rounds, scheduled times, assessment due dates, and study plans `[CONFIRMED REQUIREMENT]`.

### 3.6 Agentic Application Assistance
- **Capabilities:** Suggesting best resume version for a job, drafting tailored cover letters, identifying missing qualifications, and generating interview talking points `[CONFIRMED REQUIREMENT]`.
- **Human-in-the-Loop Approval:** The agent produces drafts; candidate must review, edit, and click "Approve" before artifacts are committed `[CONFIRMED REQUIREMENT]`.
- **External Redirect:** System prepares candidate materials and directs them to the official application destination `[CONFIRMED REQUIREMENT]`.

---

## 4. Scope Classification Matrix

| Feature / Domain | MVP (Phases 0–7) | Subsequent Releases (Phases 8–10) | Future Capabilities (Phases 11–12+) | Out of Scope |
| :--- | :---: | :---: | :---: | :---: |
| **System A: Source Registry & ATS Connectors** | ✅ `[CONFIRMED]` | — | — | — |
| **System A: Ingestion Pipeline & Normalization** | ✅ `[CONFIRMED]` | — | — | — |
| **System A: Multi-Tier Deduplication** | ✅ `[CONFIRMED]` | — | — | — |
| **System B: Candidate Profile & Auth** | ✅ `[CONFIRMED]` | — | — | — |
| **System B: Public Job Marketplace & Search** | ✅ `[CONFIRMED]` | — | — | — |
| **System B: Resume Upload & Review** | ✅ `[CONFIRMED]` | — | — | — |
| **System B: Eligibility & Match Scoring** | ✅ `[CONFIRMED]` | — | — | — |
| **System B: Saved Jobs & Notes** | — | ✅ `[CONFIRMED]` | — | — |
| **System B: Application Lifecycle Kanban** | — | ✅ `[CONFIRMED]` | — | — |
| **System B: AI Career Assistant (Cover Letters)** | — | ✅ `[CONFIRMED]` | — | — |
| **System B: Scheduled Digest Notifications** | — | ✅ `[CONFIRMED]` | — | — |
| **Platform: Admin Observability Dashboards** | — | — | ✅ `[FUTURE CAPABILITY]` | — |
| **Platform: Candidate Career Analytics** | — | — | ✅ `[FUTURE CAPABILITY]` | — |
| **Platform: Automated Form-Filling Extension** | — | — | `[OPEN QUESTION]` | — |
| **Platform: Employer / Recruiter Portal** | — | — | — | ❌ `[OUT OF SCOPE]` |
| **Platform: Autonomous Application Submissions** | — | — | — | ❌ `[OUT OF SCOPE]` |
