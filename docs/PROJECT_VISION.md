# NexJob — Master Project Vision & Strategic Identity
**Document Identifier:** `docs/PROJECT_VISION.md`  
**Status:** Approved Architectural Blueprint  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Classification Protocol:** Active

---

## 1. Product Identity & Category

- **Product Name:** NexJob `[CONFIRMED REQUIREMENT]`
- **Product Category:** Agentic Job Intelligence and Personal Career Management Platform `[CONFIRMED REQUIREMENT]`
- **Architectural Paradigm:** Autonomous Dual-System Architecture (Decoupled Background Intelligence + Candidate-Facing Application) `[CONFIRMED REQUIREMENT]`

---

## 2. Core Vision & Architectural Clarification

NexJob is founded on a core insight into recruitment technology: **job search is broken because job discovery is treated as a reactive, ephemeral query.**

In conventional platforms or generic AI chatbots, a candidate types a search, triggering a live scrape or API call. This results in brittle interactions, slow responses, rate-limiting failures, duplicate opportunities, and stale listings.

NexJob inverts this paradigm:

```mermaid
flowchart LR
    subgraph AutonomousBackground["System A: Background Ingestion (Continuous)"]
        direction TB
        SOURCES["External Job Sources<br/>(Company Sites, ATS, APIs, RSS)"]
        PIPELINE["Autonomous Ingestion Pipeline<br/>(Extract, Normalize, Deduplicate, Enrich)"]
        CATALOG[("Centralized Job Catalogue<br/>(Shared PostgreSQL Store)")]
        SOURCES --> PIPELINE --> CATALOG
    end

    subgraph UserPlatform["System B: Candidate Career Platform (Interactive)"]
        direction TB
        CANDIDATE["Candidates & Job Seekers"]
        MARKETPLACE["Job Marketplace & Search"]
        INTELLIGENCE["Personal Career Intelligence<br/>(Matching, Eligibility, Career Agent)"]
        CANDIDATE <--> MARKETPLACE
        CANDIDATE <--> INTELLIGENCE
    end

    CATALOG -->|Instant Query Access| MARKETPLACE
    CATALOG -->|Catalog Requirements| INTELLIGENCE
```

### Critical Architectural Declarations:
1. **Continuous Autonomous Ingestion:** Job discovery is a platform-level background responsibility (`System A`). Jobs are harvested independently of user activity, normalized, deduplicated, enriched with semantic metadata, and maintained in a shared central catalogue `[CONFIRMED REQUIREMENT]`.
2. **Shared Centralized Catalogue:** All platform users query a unified, pre-indexed, high-freshness job repository. The catalogue is never duplicated per candidate `[CONFIRMED REQUIREMENT]`.
3. **No On-Demand Chatbot Scraping:** Candidates interact with the existing catalogue. The platform is **NOT** a chatbot that scrapes jobs on demand `[CONFIRMED REQUIREMENT]`.
4. **Agentic Career Assistance with Guardrails:** The personal Career Agent assists users with resume alignment, match explanations, application readiness, and interview preparation, but it does **not** replace the centralized ingestion platform `[CONFIRMED REQUIREMENT]`.
5. **Deterministic Rules Over Blind Autonomy:** Business logic, security, transactions, hard eligibility evaluations, and state machines are deterministic. LLMs are reserved for unstructured text interpretation and semantic mapping `[CONFIRMED REQUIREMENT]`.

---

## 3. Target Users & Non-Exclusion Principles

NexJob is intentionally architected to support job seekers across all career stages and employment arrangements `[CONFIRMED REQUIREMENT]`.

### Primary Candidate Cohorts:
1. **Students:** Seeking internships, cooperative education (co-ops), or on-campus/part-time roles.
2. **Fresh Graduates:** Transitioning from university into first professional employment.
3. **Entry-Level Job Seekers:** Professionals with 0–2 years of relevant experience.
4. **Experienced Professionals:** Mid-to-senior individual contributors seeking lateral moves or progression.
5. **Career Switchers:** Professionals pivoting across industries or disciplines.
6. **Returning Professionals:** Individuals re-entering the workforce after career breaks or caregiving.
7. **Internship Seekers:** Individuals targeting seasonal or project-based internships.
8. **Varied Work Mode Seekers:** Candidates filtering specifically for remote, hybrid, or on-site arrangements.
9. **Diverse Employment Type Seekers:** Full-time, part-time, contract, freelance, and temporary workers.

### Architectural Invariant:
> **The system must not be restricted to any single graduation year, degree, country, career stage, or employment type.** Profile schemas, match algorithms, and eligibility checkers must be polymorphic and dynamic `[CONFIRMED REQUIREMENT]`.

---

## 4. Platform System Actors

| Actor | Category | Description | Access Rights & Scope |
| :--- | :--- | :--- | :--- |
| **Candidate** | Human User | Primary platform user managing their career, profile, resumes, saved jobs, and applications. | Scoped strictly to their own tenant/profile data and the shared public job catalogue `[CONFIRMED REQUIREMENT]`. |
| **Platform Administrator** | Human User | Operational user managing platform configuration, global settings, compliance, and user accounts. | Global operational and governance access via administrative APIs and dashboards `[CONFIRMED REQUIREMENT]`. |
| **Job-Source Operator** | Human User | Specialized operator managing source registrations, connector health, rate limits, and ingestion errors. | Access to source registries, connector telemetry, and ingestion dead-letter queues `[CONFIRMED REQUIREMENT]`. |
| **Background Workers** | Machine Agent | Automated background processes executing scheduled crawls, parsing, deduplication, and notifications. | Internal service access to raw staging stores, database queues, and ingestion pipelines `[CONFIRMED REQUIREMENT]`. |
| **External Job Providers** | External System | Third-party career sites, ATS platforms (Greenhouse, Lever, Workday), and public APIs. | External data sources accessed via permitted protocols, respecting rate limits and terms of service `[CONFIRMED REQUIREMENT]`. |
| **Recruiters / Employers** | External Actor | Hiring companies seeking talent. | **Explicitly Out of Scope** for initial horizons. Treat employer portals as an open scope question `[OUT OF SCOPE]`. |

---

## 5. Decision & Strategy Classification Index

All strategic declarations across the NexJob documentation follow this strict taxonomy:
- `[CONFIRMED REQUIREMENT]` — Explicitly approved product or architectural mandate.
- `[PROPOSED DESIGN]` — Architectural recommendation subject to technical review.
- `[OPEN QUESTION]` — Architectural or product tradeoff requiring resolution.
- `[FUTURE CAPABILITY]` — High-value feature intentionally deferred to later horizons.
- `[OUT OF SCOPE]` — Explicitly excluded from planned releases.
