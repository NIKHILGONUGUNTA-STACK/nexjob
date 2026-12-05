# NexJob — Ingestion Pipeline & Job Intelligence Architecture
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** System A Technical Specification

---

## 1. Overview of System A

System A is the autonomous, background engine of NexJob. It runs continuously and independently of user activity to discover, harvest, validate, normalize, deduplicate, enrich, and monitor job listings from authorized external job sources.

```mermaid
flowchart TD
    subgraph DiscoveryStage["1. Source Discovery & Scheduling"]
        S1["Source Registry<br/>(Company Portals, ATS, APIs, RSS)"]
        SCH["Ingestion Scheduler<br/>(Cron / Adaptive Interval)"]
        RL["Rate Limiter & Compliance Check<br/>(robots.txt, TOS, Backoff)"]
    end

    subgraph HarvestingStage["2. Harvesting & Ingestion"]
        CON["Source Connectors<br/>- Greenhouse API Connector<br/>- Lever API Connector<br/>- Workday Permitted Connector<br/>- Permitted RSS / XML Feed Connector"]
        RAW[("Raw Ingestion Store<br/>(RawJobRecord: SHA-256 Hash + Payload)")]
    end

    subgraph ProcessingStage["3. Normalization & Deduplication"]
        EXT["Information Extractor<br/>(HTML/JSON to Canonical Fields)"]
        VAL["Validation Engine<br/>(Schema completeness, active links)"]
        DEDUP["Multi-Tier Deduplication<br/>- Level 1: Exact Hash & Source External ID<br/>- Level 2: Company + Normalized Title + Location<br/>- Level 3: Fuzzy Description Similarity (MinHash/LSH)"]
    end

    subgraph IntelligenceStage["4. Enrichment & Intelligence"]
        NER["Skill & Entity Extraction (Gemini Structured Output)"]
        REQ["Requirement Categorization (Mandatory vs Preferred)"]
        COMP["Compensation & Work Arrangement Normalizer"]
        VEC["Vector Embedding Generator (pgvector / Gemini Embedding)"]
    end

    subgraph CatalogueStage["5. Central Catalogue & Lifecycle"]
        CATALOG[("Centralized Job Catalogue<br/>(Shared PostgreSQL Store)")]
        INDEX["Search Indexer (Postgres tsvector Full-Text)"]
        MONITOR["Listing Freshness & Lifecycle Monitor<br/>(HTTP Head Check / Closed Banner Detection)"]
    end

    S1 --> SCH --> RL --> CON --> RAW
    RAW --> EXT --> VAL --> DEDUP
    DEDUP -->|Unique Listing| NER --> REQ --> COMP --> VEC --> CATALOG
    DEDUP -->|Duplicate| MAP["JobSourceMapping (Record Cross-Reference)"]
    CATALOG --> INDEX
    CATALOG <--> MONITOR
```

---

## 2. Source Discovery & Legal Compliance Framework

NexJob adheres to strict ethical, legal, and operational standards for data acquisition:

1. **Hierarchy of Access Mechanisms**:
   - **Tier 1 (Preferred)**: Official Public APIs (e.g., public Greenhouse Harvest endpoints, public Lever JSON APIs, corporate open job feeds).
   - **Tier 2**: Permitted RSS/Atom feeds and structured XML feeds (e.g., standard career site syndication feeds).
   - **Tier 3**: Permitted HTML extraction where terms of service and `robots.txt` explicitly allow search engine / aggregator indexing.
   - **Strict Restriction**: Browser automation (Playwright) is used **only** when explicitly necessary, permitted by source policies, and without bypassing authentication or paywalls.
2. **Politeness & Rate Limiting**:
   - Configurable rate limits per domain (e.g., maximum 1 request per 2–5 seconds).
   - Distributed token-bucket or leaky-bucket rate limiting.
   - Comprehensive User-Agent header disclosing the bot identity, contact email, and purpose.
   - Exponential backoff with jitter on HTTP `429 (Too Many Requests)` or `503 (Service Unavailable)`.

---

## 3. The 13-Stage Ingestion Pipeline

The lifecycle of an ingested job record flows through thirteen discrete, resilient steps:

| Step | Stage Name | Description | Failure Handling / Resilience |
| :---: | :--- | :--- | :--- |
| **1** | **Source Selection** | Select enabled sources due for synchronization according to their `crawl_schedule_cron` and health metrics. | If source is marked `FAILING`, schedule with degraded exponential backoff. |
| **2** | **Rate Limiting Check** | Verify token-bucket capacity for target domain; inspect cached `robots.txt`. | Delay execution until rate window resets. |
| **3** | **Job Record Retrieval** | Fetch external payloads via appropriate `SourceConnector`. | Network errors retried up to 3 times with exponential backoff. |
| **4** | **Raw Persistence** | Store raw response payload into `RawJobRecord` with SHA-256 hash. | Immutable storage guarantees auditability and reproducibility. |
| **5** | **Information Extraction** | Parse structured JSON or clean DOM into intermediate extraction DTO. | Schema parsing errors logged; record flagged as `FAILED_EXTRACTION`. |
| **6** | **Validation** | Verify required minimum fields: non-empty Title, Company, valid Application URL, non-trivial Description ($>100$ characters). | Incomplete records discarded or flagged for manual operator review. |
| **7** | **Canonical Normalization** | Map titles to standardized taxonomy (e.g., "Sr. SWE II" $\rightarrow$ "Senior Software Engineer"), standardize employment types and ISO country codes. | Fallback to raw values if mapping confidence is low. |
| **8** | **Multi-Tier Deduplication** | Determine if opportunity is already present in the catalogue across any source. | If duplicate, link existing `Job` to new `JobSourceMapping` without duplicating catalogue rows. |
| **9** | **AI Enrichment** | Run Gemini structured extraction for fine-grained skills, experience ranges, education requirements, and work arrangements. | Graceful fallback to regex/heuristic extractors if LLM service times out. |
| **10** | **Vector Embedding** | Generate high-dimensional vector embeddings for hybrid semantic search. | Async queue processing; listing remains searchable via full-text search even if embeddings lag. |
| **11** | **Catalogue Persistence** | Atomic write to `jobs`, `job_requirements`, `job_skills` in the PostgreSQL database. | ACID transaction guarantees consistency. |
| **12** | **Search Index Refresh** | Update PostgreSQL `tsvector` columns and GIN indices. | Immediate database-level triggers. |
| **13** | **Lifecycle Monitoring** | Periodically probe published listings to detect expiration, closure, or modified requirements. | Mark `listing_status = EXPIRED` if external link returns HTTP 404/410. |

---

## 4. Multi-Tier Deduplication Architecture

External sources frequently list identical openings (e.g., posted on both a corporate ATS and a public job board, or reposted with slightly altered titles). NexJob applies a **three-tier deduplication funnel**:

```mermaid
flowchart TD
    IN["Incoming Extracted Record"] --> TIER1{"Tier 1: Exact Key Match<br/>Same Source & External ID?"}
    TIER1 -->|Yes| DUP1["Update Last Verified Timestamp<br/>Detect Content Changes (Hash Diff)"]
    TIER1 -->|No| TIER2{"Tier 2: High-Confidence Canonical Match<br/>Same Company ID + Normalized Title + Location?"}
    TIER2 -->|Yes| DUP2["Map as Cross-Source Duplicate<br/>Create JobSourceMapping<br/>Cluster under existing Job"]
    TIER2 -->|No| TIER3{"Tier 3: Fuzzy Semantic Match<br/>Same Company ID +<br/>Jaccard Title Similarity > 0.85 +<br/>Description MinHash / Cosine Similarity > 0.90?"}
    TIER3 -->|Yes| DUP3["Cluster as Reposted / Variant Opportunity"]
    TIER3 -->|No| NEW["Insert as New Canonical Job Record"]
```

### Deduplication Rules:
1. **Never Assume Same Title = Same Job**: A large company may hire 50 different "Software Engineers" across different teams. Deduplication requires company identity, location match, team/requisition indicators, and description similarity.
2. **Preserve Source Attribution**: When duplicates are detected across sources, the canonical `Job` references all contributing sources via `JobSourceMapping`, preserving the original direct application links.

---

## 5. Job Lifecycle & Freshness Monitoring

External job listings expire, are filled, or are cancelled without warning. A stale catalogue ruins candidate trust.

### 5.1 Verification Mechanisms
1. **HTTP HEAD / GET Probes**:
   Lightweight verification of `official_application_url`. Responses returning `404 Not Found`, `410 Gone`, or redirection to generic career homepages flag the listing as `CLOSED`.
2. **ATS Status Probing**:
   For Greenhouse, Lever, and other supported ATS platforms, batch status queries against public job board API endpoints verify active status with zero scraping overhead.
3. **Staleness Heuristics**:
   Listings older than 60 days with no verification are transitioned to `EXPIRED` unless explicitly re-verified.

### 5.2 Decoupled Application Invariant
> **CRITICAL ARCHITECTURAL RULE**:  
> If an external listing is marked `EXPIRED` or `CLOSED`, any candidate who has already applied to that job maintains their existing `Application` record unchanged. The application status (e.g., `INTERVIEW`, `ASSESSMENT`) is **never** automatically rejected or modified by platform ingestion updates.
