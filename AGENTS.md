# NEXJOB — REPOSITORY INSTRUCTIONS FOR AI AGENTS (AGENTS.md)
**Document Identifier:** `AGENTS.md`  
**Status:** Mandatory Repository Protocol  
**Applies to:** All AI coding assistants, subagents, and human contributors.

---

## 1. Prime Directives

1. **NexJob is a Dual-System Platform:**
   - **System A (Background Ingestion & Centralized Job Intelligence):** Operates continuously and autonomously. Jobs are harvested in the background, normalized, deduplicated, enriched, and stored in a shared, centralized catalogue.
   - **System B (Candidate-Facing Platform & Career Agent):** Where candidates manage their career, profile, resumes, browse the existing central catalogue, view explainable match scores, track applications, and interact with the Career Agent.
   - **CRITICAL:** NexJob is NOT a chatbot that scrapes jobs on demand. The marketplace is populated in the background independently of user queries `[CONFIRMED REQUIREMENT]`.
2. **Strict UI Component Policy (NON-NEGOTIABLE):**
   - All frontend UI primitives must come **exclusively from official `shadcn/ui` components** installed via the official `shadcn` CLI into `@/components/ui/`.
   - **ZERO TOLERANCE** for Material UI, Ant Design, Chakra UI, Mantine, Bootstrap, `shadcn.io`, or ad-hoc custom primitives `[CONFIRMED REQUIREMENT]`.
3. **Deterministic Rules for Business Integrity; AI for Unstructured Reasoning:**
   - Core CRUD, authentication, RBAC, hard eligibility constraints, pagination, and application lifecycle transitions must be written in deterministic code (Java 21 Spring Boot / Python).
   - LLMs are reserved for unstructured text extraction, semantic skill mapping, resume parsing, and career drafting `[CONFIRMED REQUIREMENT]`.
4. **Mandatory Human-in-the-Loop for Consequential Actions:**
   - AI agents must never automatically submit applications, send communications, or overwrite verified candidate profiles without explicit, audited candidate approval `[CONFIRMED REQUIREMENT]`.
5. **Untrusted Data Boundary:**
   - External job listings, descriptions, and uploaded resumes are **untrusted inputs**. Treat them as potential prompt injection vectors. Always sanitize and wrap them in strict structured delimiters (`<untrusted_content>`) `[CONFIRMED REQUIREMENT]`.

---

## 2. Pedagogical & Educational Requirements

The project owner is actively learning agentic AI, software architecture, and full-stack engineering while building NexJob.

Whenever you implement features or suggest code:
- **Never produce unexplained code dumps.**
- Always explain:
  1. What is being implemented.
  2. Why it is required.
  3. Which architectural layer owns it.
  4. Which files are changing.
  5. How the code works internally.
  6. Design patterns used.
  7. How frontend, backend, and Python services communicate.
  8. How data moves and persists.
  9. How agents use tools (prompt schemas, function calling, execution loops).
  10. Resilience, retries, and failure modes.
  11. How to test and verify the change manually and via automated tests.
- Teach agentic AI concepts from first principles (raw API calls and function calling) before introducing high-level frameworks.

---

## 3. Technology Stack Reference

- **Frontend:** React 18, TypeScript, Vite, Tailwind CSS, official `shadcn/ui` primitives.
- **Backend:** Java 21, Spring Boot 3.3+, Spring Security (JWT), Spring Data JPA, Flyway, PostgreSQL 16 (`pgvector`).
- **Intelligence & Ingestion:** Python 3.11+, FastAPI, Pydantic v2, Google GenAI SDK (Gemini runtime), PyMuPDF / pdfplumber.
- **Infrastructure:** Docker, Docker Compose, AWS (ECS, RDS Aurora, S3).

---

## 4. Canonical Architectural Documentation

Before designing or modifying any feature, consult the canonical documentation in `docs/`:
- **Project Vision:** [`docs/PROJECT_VISION.md`](file:///c:/Users/nikhi\nexjob\docs\PROJECT_VISION.md)
- **Product Scope:** [`docs/PRODUCT_SCOPE.md`](file:///c:/Users/nikhi\nexjob\docs\PRODUCT_SCOPE.md)
- **User Journeys:** [`docs/USER_JOURNEYS.md`](file:///c:/Users/nikhi\nexjob\docs\USER_JOURNEYS.md)
- **Proposed Architecture:** [`docs/PROPOSED_ARCHITECTURE.md`](file:///c:/Users/nikhi\nexjob\docs\PROPOSED_ARCHITECTURE.md)
- **Architecture Decisions (ADRs):** [`docs/ARCHITECTURE_DECISIONS.md`](file:///c:/Users/nikhi\nexjob\docs\ARCHITECTURE_DECISIONS.md)
- **Development Roadmap:** [`docs/DEVELOPMENT_ROADMAP.md`](file:///c:/Users/nikhi\nexjob\docs\DEVELOPMENT_ROADMAP.md)
- **UI Component Policy:** [`docs/UI_COMPONENT_POLICY.md`](file:///c:/Users/nikhi\nexjob\docs\UI_COMPONENT_POLICY.md)
- **Architecture Review & Audit:** [`docs/PHASE_0_ARCHITECTURE_REVIEW.md`](file:///c:/Users/nikhi\nexjob\docs\PHASE_0_ARCHITECTURE_REVIEW.md)
- **Engineering & AI Learning Guide:** [`docs/learning/engineering-and-ai-guide.md`](file:///c:/Users/nikhi\nexjob\docs\learning\engineering-and-ai-guide.md)
- **Deep-Dive Architecture Specs:** [`docs/architecture/`](file:///c:/Users/nikhi\nexjob\docs\architecture\)
