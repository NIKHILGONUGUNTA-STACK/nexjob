# NexJob — Agentic Job Intelligence & Personal Career Platform

**NexJob** is an enterprise-grade, agentic job intelligence and career management platform. It pairs autonomous, background job harvesting from legitimate external sources with a personalized career intelligence environment for candidates across all career stages.

---

## 1. System Overview

NexJob is architected as two decoupled systems working in unison:

```mermaid
graph LR
    subgraph SystemA["System A: Centralized Job Intelligence (Autonomous Background)"]
        direction TB
        REG["Source Registry"] --> SCHED["Scheduler"] --> HARVEST["Ingestion Pipeline"]
        HARVEST --> NORM["Normalization & Deduplication"]
        NORM --> CATALOG[("Centralized Job Catalogue<br/>(PostgreSQL + pgvector)")]
    end

    subgraph SystemB["System B: Candidate Career Platform (User-Facing)"]
        direction TB
        AUTH["Spring Security Auth"] --> PROFILE["Candidate Profile & Resumes"]
        PROFILE --> MATCH["Matching & Eligibility Engine"]
        CATALOG --> MARKET["Marketplace Browsing & Search"]
        MARKET --> TRACKER["Saved Jobs & Application Kanban"]
        TRACKER <--> AGENT["Agentic Career Assistant (HITL)"]
    end

    CATALOG -.->|Shared Job Access| MATCH
```

1. **System A — Centralized Job Intelligence Platform**:
   Continuously discovers, retrieves, normalizes, deduplicates, and enriches job postings from corporate career sites, ATS platforms (Greenhouse, Lever, etc.), public APIs, and permitted feeds into a single shared, high-freshness catalogue `[CONFIRMED REQUIREMENT]`.
2. **System B — Candidate-Facing Career Platform**:
   Provides candidates with multi-version resume parsing, human-in-the-loop data confirmation, deep catalogue search, explainable match scoring, deterministic eligibility checks, full application lifecycle tracking (Kanban), and an AI-powered Career Assistant for application readiness `[CONFIRMED REQUIREMENT]`.

---

## 2. Core Architectural Principles

- **No On-Demand Web Scraping**: Ingestion runs independently in the background; user searches hit the indexed, pre-deduplicated central catalogue `[CONFIRMED REQUIREMENT]`.
- **Deterministic Business Logic**: Authentication, permissions, database transactions, state machines, and hard eligibility constraints are implemented deterministically in Java 21 (Spring Boot) `[CONFIRMED REQUIREMENT]`.
- **Targeted AI Cognition**: Large Language Models (Google Gemini runtime via Python FastAPI) are used exclusively for unstructured text parsing, semantic skill matching, and tailored drafting `[CONFIRMED REQUIREMENT]`.
- **Strict UI Component Policy**: All frontend primitives are installed and rendered exclusively from official `shadcn/ui` components `[CONFIRMED REQUIREMENT]`.
- **Security & Privacy First**: External job descriptions and resumes are treated as untrusted data with strict indirect prompt injection defenses; candidate data is strictly isolated per tenant `[CONFIRMED REQUIREMENT]`.
- **Mandatory Human-in-the-Loop**: The Career Agent prepares and advises; consequential actions (submitting applications, modifying profiles) require explicit, audited candidate approval `[CONFIRMED REQUIREMENT]`.

---

## 3. Technology Stack Reference

| Layer | Technology | Architectural Role |
| :--- | :--- | :--- |
| **Frontend** | React 18, TypeScript, Vite, Tailwind CSS, official `shadcn/ui` | Candidate workspace, marketplace search, application kanban. |
| **Core Backend** | Java 21, Spring Boot 3.3+, Spring Security (JWT), Spring Data JPA, Flyway | Modular monolith managing IAM, catalogue, matching, and applications. |
| **Intelligence & Ingestion** | Python 3.11+, FastAPI, Pydantic v2, Google GenAI SDK (Gemini runtime), PyMuPDF | Asynchronous connectors, document parsing, embeddings, and agent loops. |
| **Database & Search** | PostgreSQL 16 with `pgvector` extension and `tsvector` full-text search | Single unified relational, full-text, and vector storage engine. |
| **Storage & Infra** | AWS S3 / Local MinIO, Docker, Docker Compose | Encrypted document store, local containerized development stack. |

---

## 4. Master Documentation Index

All architectural designs, domain models, and engineering plans are documented in detail in `docs/`:

1. [Project Vision & Strategic Identity](file:///c:/Users/nikhi/nexjob/docs/PROJECT_VISION.md)
2. [Product Scope & Feature Boundaries](file:///c:/Users/nikhi/nexjob/docs/PRODUCT_SCOPE.md)
3. [End-to-End User Journeys](file:///c:/Users/nikhi/nexjob/docs/USER_JOURNEYS.md)
4. [Proposed System Architecture](file:///c:/Users/nikhi/nexjob/docs/PROPOSED_ARCHITECTURE.md)
5. [Architecture Decision Records (ADRs)](file:///c:/Users/nikhi/nexjob/docs/ARCHITECTURE_DECISIONS.md)
6. [Master Development Roadmap (Phases 0–12)](file:///c:/Users/nikhi/nexjob/docs/DEVELOPMENT_ROADMAP.md)
7. [Frontend Architecture & Strict UI Component Policy](file:///c:/Users/nikhi/nexjob/docs/UI_COMPONENT_POLICY.md)
8. [Phase 0.2 Architecture Review & Audit](file:///c:/Users/nikhi/nexjob/docs/PHASE_0_ARCHITECTURE_REVIEW.md)
9. [Engineering & AI Learning Guide](file:///c:/Users/nikhi/nexjob/docs/learning/engineering-and-ai-guide.md)
10. [Repository Instructions for AI Agents](file:///c:/Users/nikhi/nexjob/AGENTS.md)
