-- =====================================================================
-- Flyway Migration: V5__canonical_job_catalogue.sql
-- Description: Canonical deduplicated job catalogue, normalized skills,
--              structured requirements, multi-source mappings,
--              PostgreSQL tsvector FTS, and Dead-Letter Queue (DLQ)
-- =====================================================================

-- 1. Canonical Deduplicated Job Catalogue
CREATE TABLE IF NOT EXISTS jobs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    company_id UUID REFERENCES companies(id) ON DELETE SET NULL,
    company_name VARCHAR(255) NOT NULL,
    canonical_key VARCHAR(64) NOT NULL UNIQUE,
    content_hash CHAR(64) NOT NULL,
    title VARCHAR(500) NOT NULL,
    normalized_title VARCHAR(300) NOT NULL,
    location VARCHAR(255),
    normalized_city VARCHAR(150),
    work_arrangement VARCHAR(30) NOT NULL DEFAULT 'ON_SITE',
    employment_type VARCHAR(30) NOT NULL DEFAULT 'FULL_TIME',
    seniority_level VARCHAR(40) NOT NULL DEFAULT 'MID_LEVEL',
    experience_label VARCHAR(100) NOT NULL DEFAULT 'Not mentioned',
    salary_label VARCHAR(120) NOT NULL DEFAULT 'Not mentioned',
    description_clean TEXT,
    apply_url TEXT NOT NULL,
    listing_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    enrichment_source VARCHAR(30) NOT NULL DEFAULT 'DETERMINISTIC',
    search_tsv tsvector GENERATED ALWAYS AS (
        to_tsvector(
            'english',
            coalesce(title, '') || ' ' ||
            coalesce(company_name, '') || ' ' ||
            coalesce(location, '') || ' ' ||
            coalesce(description_clean, '')
        )
    ) STORED,
    first_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_jobs_search_tsv ON jobs USING GIN (search_tsv);
CREATE INDEX IF NOT EXISTS idx_jobs_status_last_seen ON jobs (listing_status, last_seen_at DESC);
CREATE INDEX IF NOT EXISTS idx_jobs_company_id ON jobs (company_id);
CREATE INDEX IF NOT EXISTS idx_jobs_employment_mode ON jobs (employment_type, work_arrangement);

-- 2. Normalized Skills per Canonical Job
CREATE TABLE IF NOT EXISTS job_skills (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_id UUID NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    skill_name VARCHAR(120) NOT NULL,
    normalized_skill VARCHAR(120) NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_job_skills_job_id ON job_skills (job_id);
CREATE INDEX IF NOT EXISTS idx_job_skills_norm ON job_skills (normalized_skill);

-- 3. Structured Requirements per Canonical Job
CREATE TABLE IF NOT EXISTS job_requirements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_id UUID NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    requirement_type VARCHAR(40) NOT NULL,
    requirement_text TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_job_reqs_job_id ON job_requirements (job_id);

-- 4. Multi-Source Mappings (Deduplication Link Table)
CREATE TABLE IF NOT EXISTS job_source_mappings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_id UUID NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    job_source_id UUID NOT NULL REFERENCES job_sources(id) ON DELETE CASCADE,
    raw_job_record_id UUID NOT NULL UNIQUE REFERENCES raw_job_records(id) ON DELETE CASCADE,
    external_url TEXT NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_job_mappings_job_id ON job_source_mappings (job_id);
CREATE INDEX IF NOT EXISTS idx_job_mappings_source_active ON job_source_mappings (job_source_id, is_active);

-- 5. Dead-Letter Queue (DLQ) for Unparseable / Failed Records
CREATE TABLE IF NOT EXISTS dead_letter_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    raw_job_record_id UUID REFERENCES raw_job_records(id) ON DELETE CASCADE,
    job_source_id UUID REFERENCES job_sources(id) ON DELETE CASCADE,
    error_stage VARCHAR(60) NOT NULL,
    error_message TEXT NOT NULL,
    retry_count INTEGER NOT NULL DEFAULT 1,
    max_retries INTEGER NOT NULL DEFAULT 3,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_RETRY',
    last_attempted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_dlq_status ON dead_letter_records (status, retry_count);
