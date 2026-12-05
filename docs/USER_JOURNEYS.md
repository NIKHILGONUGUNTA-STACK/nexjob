# NexJob — End-to-End User Journeys
**Document Identifier:** `docs/USER_JOURNEYS.md`  
**Status:** Approved Architectural Blueprint  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Classification Protocol:** Active

---

## 1. User Journey Architecture

User journeys in NexJob reflect real-world interaction patterns across all candidate stages and background platform operations. Each journey specifies the actor, trigger, preconditions, detailed step sequence, edge cases, failure recovery, and architectural verification points.

```mermaid
flowchart TD
    subgraph BackgroundJourney["Journey 1: Background Ingestion (Autonomous)"]
        J1_START["Scheduler Cron Trigger"] --> J1_FETCH["Connector Retrieves Source Records"]
        J1_FETCH --> J1_NORM["Pipeline Normalizes & Deduplicates"]
        J1_NORM --> J1_CATALOG["Listing Published in Shared Catalogue"]
    end

    subgraph CandidateJourneys["Candidate Journeys"]
        J2_START["Candidate Discovers NexJob"] --> J2_BROWSE["Journey 3: Public Marketplace Browsing"]
        J2_BROWSE --> J2_AUTH["Candidate Registers / Authenticates"]
        J2_AUTH --> J2_RESUME["Journey 2: Resume Ingestion & Review"]
        J2_RESUME --> J2_MATCH["Journey 4: Personalized Matching & Eligibility"]
        J2_MATCH --> J2_PREP["Journey 5: AI-Assisted Application Prep"]
        J2_PREP --> J2_TRACK["Journey 6: Application Lifecycle Management"]
    end

    J1_CATALOG -.->|Shared Ingested Jobs| J2_BROWSE
    J1_CATALOG -.->|Catalogue Criteria| J2_MATCH
```

---

## 2. Detailed Journey Specifications

---

### Journey 1: Background Job Ingestion & Catalogue Publication
- **Actor:** Background Worker (System A).
- **Trigger:** Scheduled cron interval or operator trigger.
- **Preconditions:** Source connector enabled; domain rate limiter has available token capacity.
- **Step Sequence:**
  1. Scheduler evaluates enabled sources due for synchronization.
  2. Rate limiter confirms no domain block; inspects cached `robots.txt` compliance `[CONFIRMED REQUIREMENT]`.
  3. Connector pulls job payloads (via public ATS API, RSS, or permitted HTML extraction).
  4. Worker writes raw response into `raw_job_records` with SHA-256 hash `[CONFIRMED REQUIREMENT]`.
  5. Pipeline validates mandatory fields (Title, Company, Description $>100$ chars, Valid Application Link).
  6. Title and locations normalized to standard canonical entities.
  7. Multi-tier deduplication checks:
     - Tier 1: Exact source ID match $\rightarrow$ update verification timestamp.
     - Tier 2: Company + Title + Location match $\rightarrow$ link via `JobSourceMapping`.
     - Tier 3: Novel opportunity $\rightarrow$ insert canonical `Job` record `[CONFIRMED REQUIREMENT]`.
  8. Gemini structured enrichment extracts skills, experience years, education, and work arrangement.
  9. PostgreSQL full-text search index (`tsvector`) and vector embeddings are generated.
  10. Job listing transitions to `ACTIVE` in central catalogue `[CONFIRMED REQUIREMENT]`.
- **Edge Cases & Failure Recovery:**
  - *External API HTTP 429:* Connector applies exponential backoff with jitter, pausing source for 15 minutes.
  - *Malformed Payload:* Extraction failure flags raw record as `FAILED_EXTRACTION`; pipeline continues processing remaining listings without halting.

---

### Journey 2: Candidate Onboarding & Resume Verification (HITL)
- **Actor:** Candidate (Student, Fresher, or Professional).
- **Trigger:** Candidate navigates to Profile $\rightarrow$ Resumes $\rightarrow$ "Upload Resume".
- **Preconditions:** Candidate is authenticated.
- **Step Sequence:**
  1. Candidate uploads PDF or DOCX file (max 10MB) via drag-and-drop.
  2. Backend validates magic-byte MIME type and uploads binary to private encrypted S3 bucket.
  3. Spring Boot invokes Python Intelligence Service (`POST /api/v1/resumes/parse`).
  4. Python parser extracts clean text using PyMuPDF; invokes Gemini with strict Pydantic JSON schema.
  5. Gemini outputs structured entities: contact info, education, work experience, projects, skills, certifications.
  6. Parsed entities saved with `is_verified_by_user = false` `[CONFIRMED REQUIREMENT]`.
  7. Frontend displays interactive **Candidate Review Screen**:
     - Parsed data shown in editable form cards.
     - Ambiguous or low-confidence extractions highlighted with warning badges.
  8. Candidate reviews, edits typos, adds missing items, and clicks "Confirm Profile".
  9. Backend updates `CandidateProfile`, flips flag to `is_verified_by_user = true`, and computes profile completeness score `[CONFIRMED REQUIREMENT]`.
- **Safety Invariant:**
  > Zero AI-extracted data is committed as verified truth without explicit candidate inspection `[CONFIRMED REQUIREMENT]`.

---

### Journey 3: Candidate Public Job Browsing (No Resume Required)
- **Actor:** Unauthenticated Visitor or New Candidate.
- **Trigger:** Navigates to `/jobs`.
- **Preconditions:** None.
- **Step Sequence:**
  1. Frontend sends paginated query to `GET /api/v1/jobs` with default sorting (`publication_date DESC`).
  2. Backend executes indexed SQL query across active catalogue entries, returning listings with company logos, normalized titles, locations, and work arrangements `[CONFIRMED REQUIREMENT]`.
  3. User filters by `work_arrangement = REMOTE` and `employment_type = INTERNSHIP`.
  4. Query updates dynamically without full page reload; results render in responsive shadcn/ui cards.
  5. User selects a job card; detailed drawer opens displaying extracted requirements and direct external application URL.
- **Architectural Invariant:**
  > The job marketplace operates fully independently of candidate resume completion `[CONFIRMED REQUIREMENT]`.

---

### Journey 4: Personalized Matching & Eligibility Evaluation
- **Actor:** Authenticated Candidate with completed profile.
- **Trigger:** Candidate opens Job Details or views "Recommended Jobs" tab.
- **Preconditions:** Candidate has confirmed profile attributes.
- **Step Sequence:**
  1. Backend retrieves canonical job requirements and candidate profile attributes.
  2. **Deterministic Eligibility Evaluation:**
     - Checks degree qualification (e.g., Bachelor's in CS required $\leftrightarrow$ Candidate has Bachelor's in CS $\rightarrow$ Pass).
     - Checks graduation year constraint (e.g., 2024/2025 grads $\leftrightarrow$ Candidate graduated 2024 $\rightarrow$ Pass).
     - Checks visa sponsorship requirements $\rightarrow$ flags `UNCERTAIN` if candidate did not specify status `[CONFIRMED REQUIREMENT]`.
  3. **Multi-Factor Match Calculation:**
     - Overlapping required skills ($W = 0.40$).
     - Relevant experience tenure ($W = 0.25$).
     - Location & work arrangement alignment ($W = 0.20$).
     - Semantic embedding vector cosine similarity ($W = 0.15$).
  4. Frontend renders **Match Compatibility Badge** (e.g., "88% Match") and **Eligibility Chip** (`ELIGIBLE` in green, `UNCERTAIN` in amber).
  5. Candidate expands "Why This Match?" panel to see structured explanations:
     - *"Matches 5 of your skills: React, TypeScript, Java, Spring Boot, PostgreSQL."*
     - *"Missing skill: Kubernetes (listed as preferred, not required)."*
- **Safety Invariant:**
  > Missing data points must never automatically mark a candidate as `INELIGIBLE` `[CONFIRMED REQUIREMENT]`.

---

### Journey 5: AI-Assisted Application Preparation (HITL Gate)
- **Actor:** Authenticated Candidate.
- **Trigger:** Candidate clicks "Prepare Application with Career Agent" on a target job.
- **Preconditions:** Job is active; candidate has at least one confirmed resume version.
- **Step Sequence:**
  1. Frontend dispatches `POST /api/v1/agents/tasks` (`task_type = APPLICATION_PREP`).
  2. Orchestrator initializes `AgentTask` record in database; sends authorized context (Job Requirements + Candidate Profile + Selected Resume) to Career Agent.
  3. Career Agent analyzes alignment gaps; identifies key talking points from candidate projects.
  4. Agent invokes drafting tool to produce:
     - Tailored cover letter highlighting relevant projects.
     - Suggested adjustments for resume bullet phrasing.
     - Potential screening interview questions tailored to this role.
  5. Task transitions to `AWAITING_APPROVAL` status `[CONFIRMED REQUIREMENT]`.
  6. Frontend opens **Application Preparation Workspace**:
     - Side-by-side diff viewer displaying proposed cover letter text and resume highlights.
     - Explicit action buttons: "Edit in Place", "Approve & Save", "Reject Draft".
  7. Candidate reviews text, modifies a paragraph, and clicks "Approve & Save".
  8. System saves draft to candidate workspace, marks task `COMPLETED`, and displays official application link with instructions.
- **Safety Invariant:**
  > The system never auto-submits applications. Candidate clicks external official application link to submit directly to the employer `[CONFIRMED REQUIREMENT]`.

---

### Journey 6: Application Lifecycle Management
- **Actor:** Candidate.
- **Trigger:** Candidate submits application on external company portal.
- **Preconditions:** Job saved in candidate workspace.
- **Step Sequence:**
  1. Candidate returns to NexJob and clicks "Mark as Applied".
  2. Modal prompts for application date and resume version used.
  3. Application moves to `APPLIED` column on candidate's interactive Kanban board `[CONFIRMED REQUIREMENT]`.
  4. Candidate receives an assessment invite; updates status to `ASSESSMENT`, records due date and study plan.
  5. Later, candidate records interview rounds (`Technical Screen`, `System Design`) with scheduled dates.
  6. Ingestion pipeline detects external job listing has expired $\rightarrow$ listing status changes to `EXPIRED` in catalogue.
  7. Candidate's application remains in `INTERVIEW` status on their board without disturbance `[CONFIRMED REQUIREMENT]`.

---

### Journey 7: Source Operator Health & Telemetry
- **Actor:** Job-Source Operator / Platform Administrator.
- **Trigger:** Operator opens Ingestion Telemetry Dashboard (`/admin/ingestion`).
- **Preconditions:** Operator has `ROLE_OPERATOR` or `ROLE_ADMIN`.
- **Step Sequence:**
  1. Dashboard displays real-time health metrics per source: sync latency, harvest counts, error logs, and duplicate ratios.
  2. Operator notices an ATS source in `DEGRADED` status due to altered API pagination.
  3. Operator updates connector configuration JSON via UI; clicks "Trigger Test Sync".
  4. Test run succeeds; source health flips to `HEALTHY`.
