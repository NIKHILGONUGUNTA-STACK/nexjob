# NexJob — API Architecture & Interface Specifications
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** Core Interface Specification

---

## 1. RESTful Standards & Architectural Conventions

All NexJob backend APIs follow strict RESTful conventions, returning JSON payloads over HTTPS with consistent status codes, error shapes, and pagination envelopes.

### 1.1 URI Design Principles
- Standard prefix: `/api/v1`
- Resource-oriented nouns: `/api/v1/jobs`, `/api/v1/candidate/profile`, `/api/v1/applications`
- Hierarchy for scoped resources: `/api/v1/resumes/{resumeId}/versions`
- Kebab-case for URL segments: `/api/v1/job-sources`, `/api/v1/saved-jobs`

### 1.2 Standard Response Envelopes

#### Paginated Collection Response:
```json
{
  "success": true,
  "data": [ ... ],
  "pagination": {
    "page": 1,
    "size": 20,
    "total_elements": 1420,
    "total_pages": 71,
    "has_next": true,
    "has_previous": false
  },
  "timestamp": "2026-11-28T15:45:00Z"
}
```

#### Standard Error Envelope:
```json
{
  "success": false,
  "error": {
    "code": "RESOURCE_NOT_FOUND",
    "message": "The requested job listing was not found or has been removed.",
    "details": [
      {
        "field": "jobId",
        "issue": "No active job exists with ID 8a2e1d74-..."
      }
    ]
  },
  "timestamp": "2026-11-28T15:45:00Z"
}
```

---

## 2. Core API Endpoint Catalog

### 2.1 Authentication & Identity (`/api/v1/auth`)
- `POST /api/v1/auth/register`: Create candidate account.
- `POST /api/v1/auth/login`: Authenticate and issue JWT access & refresh tokens.
- `POST /api/v1/auth/refresh`: Refresh expired JWT access token.
- `POST /api/v1/auth/logout`: Revoke active refresh token.
- `GET  /api/v1/auth/me`: Retrieve authenticated user identity & roles.

### 2.2 Candidate Profile & Workspace (`/api/v1/candidate`)
- `GET  /api/v1/candidate/profile`: Retrieve comprehensive candidate profile.
- `PUT  /api/v1/candidate/profile`: Update personal, education, experience, or skill attributes.
- `GET  /api/v1/candidate/preferences`: Retrieve job search preferences.
- `PUT  /api/v1/candidate/preferences`: Update target titles, locations, compensation, and work arrangements.

### 2.3 Resumes & Documents (`/api/v1/resumes`)
- `GET  /api/v1/resumes`: List candidate resumes and available versions.
- `POST /api/v1/resumes/upload`: Upload new resume binary (multipart/form-data). Triggers background parsing.
- `GET  /api/v1/resumes/{resumeId}/versions/{versionId}`: Retrieve parsed structured data and extraction status.
- `PUT  /api/v1/resumes/{resumeId}/versions/{versionId}/confirm`: Candidate review checkpoint confirming or editing parsed resume data.

### 2.4 Centralized Job Catalogue (`/api/v1/jobs`)
- `GET  /api/v1/jobs`: Query central job catalogue.
  - *Query Parameters*: `query`, `location`, `work_arrangement` (`REMOTE`,`HYBRID`,`ON_SITE`), `employment_type`, `experience_min`, `experience_max`, `skills`, `company_id`, `published_after`, `page`, `size`, `sort`.
- `GET  /api/v1/jobs/{jobId}`: Retrieve detailed canonical job listing, extracted requirements, required skills, and source attribution.
- `GET  /api/v1/jobs/{jobId}/compatibility`: Calculate on-demand match score and detailed eligibility breakdown for authenticated candidate.

### 2.5 Candidate Matching & Recommendations (`/api/v1/matching`)
- `GET  /api/v1/matching/recommendations`: Retrieve personalized job recommendations based on candidate profile and preferences.
- `GET  /api/v1/matching/jobs/{jobId}/explanation`: Retrieve structured breakdown explaining why a job is recommended and identifying skill gaps.

### 2.6 Saved Jobs & Workspaces (`/api/v1/saved-jobs`)
- `GET    /api/v1/saved-jobs`: List candidate saved opportunities with personal notes and deadlines.
- `POST   /api/v1/saved-jobs`: Save a job opportunity (`{ jobId, priority, notes }`).
- `PATCH  /api/v1/saved-jobs/{savedJobId}`: Update priority, deadline, or personal notes.
- `DELETE /api/v1/saved-jobs/{savedJobId}`: Remove job from saved list.

### 2.7 Application Lifecycle (`/api/v1/applications`)
- `GET    /api/v1/applications`: List candidate applications across all lifecycle stages.
- `POST   /api/v1/applications`: Create new application record (`{ jobId, resumeVersionId, status }`).
- `GET    /api/v1/applications/{applicationId}`: Retrieve full application details, history, interviews, and notes.
- `PATCH  /api/v1/applications/{applicationId}/status`: Update status (`PREPARING`, `APPLIED`, `INTERVIEW`, `OFFER`, etc.) with transition notes.
- `POST   /api/v1/applications/{applicationId}/interviews`: Schedule interview round.
- `POST   /api/v1/applications/{applicationId}/assessments`: Record assessment details.

### 2.8 Agentic Career Assistant (`/api/v1/agents`)
- `POST /api/v1/agents/tasks`: Initiate an agentic task (e.g., `RESUME_TAILORING`, `COVER_LETTER_DRAFT`, `INTERVIEW_PREP`).
- `GET  /api/v1/agents/tasks/{taskId}`: Poll execution status, tool outputs, and generated drafts.
- `POST /api/v1/agents/tasks/{taskId}/approve`: Explicit human approval of agent-generated artifacts.
- `POST /api/v1/agents/chat`: Interactive conversational turn with Career Agent.

### 2.9 Platform Operations & Source Registry (Admin / Operator: `/api/v1/admin`)
- `GET  /api/v1/admin/sources`: List configured job sources and sync health.
- `POST /api/v1/admin/sources`: Register new job source and connector configuration.
- `POST /api/v1/admin/sources/{sourceId}/trigger-sync`: Manually trigger ingestion run.
- `GET  /api/v1/admin/metrics/ingestion`: Ingestion throughput, duplicate rate, and error logs.
