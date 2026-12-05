# NexJob — Data Architecture & Domain Model
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** Core Data Architecture

---

## 1. Data Ownership & Partitioning Philosophy

NexJob enforces a strict, architectural bifurcation between **Shared Platform Data** and **User-Specific Candidate Data**. This boundary prevents data leakage, guarantees compliance with global privacy regulations (GDPR, CCPA), and ensures multi-tenant isolation.

```mermaid
erDiagram
    %% Platform Shared Domain
    COMPANY ||--o{ JOB_SOURCE : operates
    JOB_SOURCE ||--o{ SOURCE_CONNECTOR : configures
    SOURCE_CONNECTOR ||--o{ RAW_JOB_RECORD : ingests
    RAW_JOB_RECORD ||--o| JOB : "normalizes to"
    JOB ||--o{ JOB_REQUIREMENT : defines
    JOB ||--o{ JOB_SKILL : requires
    JOB ||--o{ JOB_STATUS_HISTORY : tracks
    JOB ||--o{ JOB_SOURCE_MAPPING : maps

    %% Candidate Private Domain
    USER ||--o{ ROLE : has
    USER ||--|| CANDIDATE_PROFILE : owns
    CANDIDATE_PROFILE ||--o{ EDUCATION : includes
    CANDIDATE_PROFILE ||--o{ EXPERIENCE : includes
    CANDIDATE_PROFILE ||--o{ CANDIDATE_SKILL : possesses
    CANDIDATE_PROFILE ||--o{ PROJECT : showcases
    CANDIDATE_PROFILE ||--o{ RESUME : uploads
    RESUME ||--o{ RESUME_VERSION : versions
    CANDIDATE_PROFILE ||--o{ CANDIDATE_PREFERENCE : configures

    %% Intersection / Engagement Domain
    CANDIDATE_PROFILE ||--o{ SAVED_JOB : saves
    JOB ||--o{ SAVED_JOB : "saved by"
    CANDIDATE_PROFILE ||--o{ APPLICATION : submits
    JOB ||--o{ APPLICATION : "targeted by"
    APPLICATION ||--o{ APPLICATION_STATUS_HISTORY : records
    APPLICATION ||--o{ APPLICATION_DOCUMENT : attaches
    APPLICATION ||--o{ INTERVIEW : schedules
    APPLICATION ||--o{ ASSESSMENT : completes

    %% Intelligence & Matching Domain
    CANDIDATE_PROFILE ||--o{ MATCH_RESULT : evaluates
    JOB ||--o{ MATCH_RESULT : evaluated_in
    CANDIDATE_PROFILE ||--o{ ELIGIBILITY_ASSESSMENT : checks
    JOB ||--o{ ELIGIBILITY_ASSESSMENT : criteria_from

    %% Operational & Governance Domain
    USER ||--o{ NOTIFICATION : receives
    USER ||--o{ AGENT_TASK : initiates
    AGENT_TASK ||--o{ AGENT_EXECUTION : executes
    USER ||--o{ AUDIT_EVENT : audited
```

---

## 2. Shared Platform Data Domain

The Shared Platform Data Domain represents public, curated, and centralized recruitment information. No user owns this data; it is ingested, enriched, and maintained by the platform.

### 2.1 Core Platform Entities

#### 1. `Company`
Represents an employer organization.
- **Attributes**: `id` (UUID), `name` (VARCHAR), `slug` (VARCHAR, unique), `website_url` (VARCHAR), `logo_url` (VARCHAR), `industry` (VARCHAR), `company_size` (VARCHAR), `headquarters_location` (VARCHAR), `verified` (BOOLEAN), `created_at`, `updated_at`.
- **Indices**: Unique index on `slug`, full-text index on `name`.

#### 2. `JobSource`
Represents an authorized external origin of job openings (e.g., "Google Careers", "Greenhouse - Stripe", "Workday - Airbnb").
- **Attributes**: `id` (UUID), `company_id` (UUID, nullable for multi-company boards), `name` (VARCHAR), `source_type` (`COMPANY_CAREER_SITE`, `ATS_GREENHOUSE`, `ATS_LEVER`, `ATS_WORKDAY`, `PUBLIC_API`, `PERMITTED_RSS`, `APPROVED_BOARD`), `base_url` (VARCHAR), `is_enabled` (BOOLEAN), `crawl_schedule_cron` (VARCHAR), `rate_limit_per_minute` (INT), `concurrency_limit` (INT), `health_status` (`HEALTHY`, `DEGRADED`, `FAILING`, `PAUSED`), `last_successful_sync_at` (TIMESTAMP), `consecutive_failure_count` (INT), `created_at`, `updated_at`.
- **Governance**: Must have explicit compliance metadata (`robots_txt_status`, `terms_checked`, `access_method`).

#### 3. `SourceConnector`
Technical execution configuration for a specific `JobSource`.
- **Attributes**: `id` (UUID), `job_source_id` (UUID), `connector_class` (VARCHAR, e.g., `GreenhouseAtsConnector`), `config_json` (JSONB, credentials, API endpoints, CSS selectors, pagination parameters), `timeout_seconds` (INT), `retry_limit` (INT), `created_at`, `updated_at`.

#### 4. `RawJobRecord`
Immutable staging store for harvested records before normalization. Ensures auditability and replayability.
- **Attributes**: `id` (UUID), `source_connector_id` (UUID), `external_job_id` (VARCHAR), `external_url` (VARCHAR), `raw_content` (TEXT), `raw_content_type` (`JSON`, `HTML`, `XML`), `content_hash` (CHAR 64, SHA-256 of raw body), `harvested_at` (TIMESTAMP), `processing_status` (`PENDING`, `PROCESSED`, `FAILED`, `DUPLICATE`, `SKIPPED`), `error_message` (TEXT).
- **Partitioning**: Partitioned by month (`harvested_at`) for efficient lifecycle pruning.

#### 5. `Job` (The Canonical Job Record)
The primary canonical listing published in the centralized job catalogue.
- **Attributes**:
  - `id` (UUID, PK)
  - `canonical_slug` (VARCHAR, unique)
  - `company_id` (UUID, FK to `Company`)
  - `title` (VARCHAR)
  - `normalized_title` (VARCHAR)
  - `description_raw` (TEXT)
  - `description_clean` (TEXT)
  - `employment_type` (`FULL_TIME`, `PART_TIME`, `CONTRACT`, `INTERNSHIP`, `TEMPORARY`)
  - `work_arrangement` (`REMOTE`, `HYBRID`, `ON_SITE`)
  - `primary_location` (VARCHAR)
  - `country_code` (CHAR 2)
  - `city` (VARCHAR)
  - `state_province` (VARCHAR)
  - `is_worldwide_remote` (BOOLEAN)
  - `compensation_min` (NUMERIC, nullable)
  - `compensation_max` (NUMERIC, nullable)
  - `compensation_currency` (CHAR 3, e.g., "USD", "INR")
  - `compensation_interval` (`YEARLY`, `MONTHLY`, `HOURLY`)
  - `experience_min_years` (NUMERIC 4,1)
  - `experience_max_years` (NUMERIC 4,1)
  - `seniority_level` (`ENTRY_LEVEL`, `MID_LEVEL`, `SENIOR`, `LEAD`, `DIRECTOR`, `EXECUTIVE`, `INTERN`)
  - `publication_date` (TIMESTAMP)
  - `application_deadline` (TIMESTAMP, nullable)
  - `official_application_url` (VARCHAR)
  - `listing_status` (`ACTIVE`, `EXPIRED`, `CLOSED`, `ARCHIVED`)
  - `deduplication_cluster_id` (UUID, grouping identical postings across sources)
  - `title_tsv` (tsvector, full-text index)
  - `description_tsv` (tsvector, full-text index)
  - `embedding` (vector(1536) or vector(768), semantic representation)
  - `first_discovered_at` (TIMESTAMP)
  - `last_verified_at` (TIMESTAMP)
  - `created_at`, `updated_at`
- **Indices**:
  - GIN on `title_tsv`, `description_tsv`
  - HNSW index on `embedding` (`vector_cosine_ops`)
  - B-tree on `(listing_status, publication_date DESC)`
  - B-tree on `(company_id, listing_status)`
  - B-tree on `(work_arrangement, country_code)`

#### 6. `JobRequirement`
Granular structured requirements extracted from the job description.
- **Attributes**: `id` (UUID), `job_id` (UUID, FK), `requirement_type` (`EDUCATION`, `EXPERIENCE`, `SKILL`, `CERTIFICATION`, `VISA_STATUS`, `OTHER`), `is_mandatory` (BOOLEAN), `description` (TEXT), `extracted_entity_json` (JSONB, e.g. `{"degree": "Bachelor", "field": "Computer Science", "min_cgpa": 7.5}`), `provenance_text` (TEXT, verbatim snippet from listing), `confidence_score` (FLOAT), `created_at`.

#### 7. `JobSkill`
Extracted skills mapped to canonical taxonomy.
- **Attributes**: `id` (UUID), `job_id` (UUID, FK), `skill_name` (VARCHAR), `canonical_skill_id` (UUID, FK), `is_required` (BOOLEAN), `weight` (FLOAT), `provenance_snippet` (TEXT).

#### 8. `JobStatusHistory`
Audit trail of external listing status changes.
- **Attributes**: `id` (UUID), `job_id` (UUID, FK), `previous_status` (VARCHAR), `new_status` (VARCHAR), `detection_method` (`HTTP_404`, `HTML_CLOSED_BANNER`, `API_REMOVED`, `MANUAL_OVERRIDE`), `detected_at` (TIMESTAMP).

#### 9. `JobSourceMapping`
Maintains attribution across multiple sources referencing the same opportunity.
- **Attributes**: `id` (UUID), `job_id` (UUID, FK), `job_source_id` (UUID, FK), `external_job_id` (VARCHAR), `external_url` (VARCHAR), `first_seen_at` (TIMESTAMP), `last_seen_at` (TIMESTAMP).

---

## 3. User-Specific Candidate Data Domain

Candidate data is strictly private. All queries in this domain must be scoped to the authenticated `user_id`.

### 3.1 Candidate Profile & Artifacts

#### 1. `User` & `Role`
- **Attributes**: `id` (UUID, PK), `email` (VARCHAR, unique), `password_hash` (VARCHAR), `first_name` (VARCHAR), `last_name` (VARCHAR), `phone` (VARCHAR), `is_email_verified` (BOOLEAN), `is_active` (BOOLEAN), `created_at`, `updated_at`.
- **Roles**: `ROLE_CANDIDATE`, `ROLE_ADMIN`, `ROLE_OPERATOR`.

#### 2. `CandidateProfile`
Comprehensive, candidate-controlled career profile.
- **Attributes**:
  - `id` (UUID, PK)
  - `user_id` (UUID, FK, unique)
  - `headline` (VARCHAR)
  - `bio` (TEXT)
  - `current_location` (VARCHAR)
  - `country_code` (CHAR 2)
  - `career_stage` (`STUDENT`, `FRESH_GRADUATE`, `ENTRY_LEVEL`, `MID_CAREER`, `SENIOR_PROFESSIONAL`, `CAREER_SWITCHER`, `RETURNING_PROFESSIONAL`)
  - `total_experience_months` (INT)
  - `highest_education_level` (`HIGH_SCHOOL`, `ASSOCIATE`, `BACHELOR`, `MASTER`, `DOCTORATE`, `BOOTCAMP`, `SELF_TAUGHT`)
  - `work_authorization_status` (VARCHAR, e.g., "US Citizen", "H1B", "EU Citizen", "Indian Citizen")
  - `requires_visa_sponsorship` (BOOLEAN)
  - `profile_completeness_percentage` (INT)
  - `profile_embedding` (vector(1536) or vector(768))
  - `created_at`, `updated_at`

#### 3. `Education`, `Experience`, `CandidateSkill`, `Project`, `Certification`
Granular structured profile components. Every entry has:
- `is_verified_by_user` (BOOLEAN): Defaults to `true` if entered manually, `false` if parsed from resume until candidate confirms.
- `extraction_provenance` (JSONB): Documents whether it came from a resume upload, which version, and confidence score.

#### 4. `Resume` & `ResumeVersion`
- **`Resume`**: `id` (UUID), `candidate_profile_id` (UUID, FK), `title` (VARCHAR, e.g., "Fullstack Engineering Resume"), `is_default` (BOOLEAN), `created_at`.
- **`ResumeVersion`**: `id` (UUID), `resume_id` (UUID, FK), `version_number` (INT), `storage_key` (VARCHAR, S3 object path), `file_name` (VARCHAR), `file_size_bytes` (INT), `mime_type` (VARCHAR), `file_hash` (CHAR 64, SHA-256), `parsed_text` (TEXT), `parsed_data_json` (JSONB, raw Pydantic output), `parse_status` (`PENDING`, `PARSED`, `FAILED`, `CONFIRMED`), `created_at`.

#### 5. `CandidatePreference`
Candidate's employment preferences.
- **Attributes**: `id` (UUID), `candidate_profile_id` (UUID, FK), `preferred_job_titles` (TEXT[]), `preferred_locations` (TEXT[]), `preferred_work_arrangements` (`REMOTE`, `HYBRID`, `ON_SITE` array), `preferred_employment_types` (TEXT[]), `minimum_compensation` (NUMERIC), `target_industries` (TEXT[]), `open_to_relocation` (BOOLEAN).

---

## 4. Interaction, Matching & Lifecycle Domain

This domain records candidate interaction with the shared catalogue.

### 4.1 Saved Jobs, Applications & Matching

#### 1. `SavedJob`
- **Attributes**: `id` (UUID), `candidate_profile_id` (UUID, FK), `job_id` (UUID, FK), `priority` (`LOW`, `MEDIUM`, `HIGH`), `personal_notes` (TEXT), `target_application_deadline` (TIMESTAMP), `created_at`, `updated_at`.
- **Constraints**: Unique constraint on `(candidate_profile_id, job_id)`.

#### 2. `Application`
Tracks an individual candidate's application lifecycle for a specific job.
- **Attributes**:
  - `id` (UUID, PK)
  - `candidate_profile_id` (UUID, FK)
  - `job_id` (UUID, FK)
  - `resume_version_id` (UUID, FK, specific resume snapshot used)
  - `current_status` (`SAVED`, `PREPARING`, `READY_TO_APPLY`, `APPLIED`, `ASSESSMENT`, `INTERVIEW`, `OFFER`, `REJECTED`, `WITHDRAWN`)
  - `application_date` (TIMESTAMP)
  - `submission_method` (`EXTERNAL_REDIRECT`, `DIRECT_PORTAL_AUTOMATION`, `MANUAL_ENTRY`)
  - `custom_cover_letter_text` (TEXT)
  - `screening_answers_json` (JSONB)
  - `next_follow_up_date` (DATE)
  - `created_at`, `updated_at`
- **Architectural Invariant**: An application is an independent candidate asset. If the underlying `Job` record changes status to `EXPIRED` or `CLOSED`, the candidate's `Application` status **remains unchanged**.

#### 3. `ApplicationStatusHistory`
Complete audit log of application progress.
- **Attributes**: `id` (UUID), `application_id` (UUID, FK), `from_status` (VARCHAR), `to_status` (VARCHAR), `notes` (TEXT), `changed_by` (`CANDIDATE`, `AGENT_RECOMMENDATION`, `EMAIL_SYNC`), `changed_at` (TIMESTAMP).

#### 4. `Interview` & `Assessment`
Structured sub-records tied to an active application.
- `Interview`: `id`, `application_id`, `round_name` (e.g., "Technical Screen", "System Design"), `scheduled_at`, `interviewer_details`, `preparation_notes`, `completed`, `feedback`.
- `Assessment`: `id`, `application_id`, `assessment_name`, `platform`, `due_date`, `completed_at`, `study_plan_json`.

#### 5. `MatchResult` & `EligibilityAssessment`
Cached, candidate-specific intelligence outputs computed on demand or periodically.
- **`MatchResult`**: `id`, `candidate_profile_id`, `job_id`, `overall_match_score` (FLOAT, 0.0–100.0), `skill_match_score` (FLOAT), `experience_match_score` (FLOAT), `preference_match_score` (FLOAT), `match_explanation_json` (JSONB, explaining positive and missing factors), `calculated_at` (TIMESTAMP).
- **`EligibilityAssessment`**: `id`, `candidate_profile_id`, `job_id`, `eligibility_status` (`ELIGIBLE`, `INELIGIBLE`, `UNCERTAIN`), `reasons_json` (JSONB, structured evaluation of each hard requirement), `missing_data_points` (TEXT[]), `evaluated_at` (TIMESTAMP).

---

## 5. Agentic & Governance Domain

#### 1. `AgentTask` & `AgentExecution`
Records all actions performed by or with the AI Career Assistant.
- **`AgentTask`**: `id` (UUID), `user_id` (UUID, FK), `task_type` (`RESUME_TAILORING`, `COVER_LETTER_DRAFT`, `INTERVIEW_PREPARATION`, `APPLICATION_READINESS_REVIEW`), `input_payload_json` (JSONB), `task_status` (`PENDING`, `IN_PROGRESS`, `AWAITING_APPROVAL`, `COMPLETED`, `FAILED`, `REJECTED`), `requires_human_approval` (BOOLEAN), `created_at`, `completed_at`.
- **`AgentExecution`**: `id` (UUID), `agent_task_id` (UUID, FK), `step_number` (INT), `tool_called` (VARCHAR), `tool_arguments_json` (JSONB), `tool_output_json` (JSONB), `llm_prompt_tokens` (INT), `llm_completion_tokens` (INT), `llm_latency_ms` (INT), `executed_at` (TIMESTAMP).

#### 2. `AuditEvent`
Security and compliance audit trail.
- **Attributes**: `id` (UUID), `user_id` (UUID, nullable), `action` (VARCHAR), `resource_type` (VARCHAR), `resource_id` (VARCHAR), `ip_address` (VARCHAR), `user_agent` (VARCHAR), `payload_diff_json` (JSONB), `timestamp` (TIMESTAMP).

---

## 6. Schema Migration Strategy & Integrity Rules

1. **Evolutionary Migrations**:
   All database schema changes are managed via **Flyway** in the Spring Boot backend (`src/main/resources/db/migration/V1__...sql`).
2. **Strict Foreign Key Constraints with Cascade Rules**:
   - Deleting a `User` cascades to delete their `CandidateProfile`, `SavedJob`, `Application`, and `Resume` records (complete Right to Erasure / GDPR compliance).
   - Deleting a `JobSource` never cascades to delete already verified `Job` records; it merely detaches the source mapping.
3. **Optimistic Locking**:
   Critical mutable records (`CandidateProfile`, `Application`, `ResumeVersion`) feature `@Version private Long version;` to prevent race conditions during concurrent updates.
