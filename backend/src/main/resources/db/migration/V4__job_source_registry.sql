-- =====================================================================
-- Flyway Migration: V4__job_source_registry.sql
-- Description: Centralized Company & Job Source Registry (System A)
--              and Raw Harvested Job Records with SHA-256 idempotency
-- =====================================================================

-- 1. Companies Registry (Categorized & Prioritized P0-P3)
CREATE TABLE IF NOT EXISTS companies (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL UNIQUE,
    slug VARCHAR(255) NOT NULL UNIQUE,
    website_url TEXT,
    careers_url TEXT,
    logo_url TEXT,
    industry VARCHAR(100),
    category VARCHAR(100) NOT NULL,
    company_type VARCHAR(60) NOT NULL,
    company_stage VARCHAR(60) NOT NULL,
    headquarters VARCHAR(255),
    hiring_countries TEXT,
    hiring_cities TEXT,
    priority VARCHAR(10) NOT NULL DEFAULT 'P2',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_companies_category ON companies (category);
CREATE INDEX IF NOT EXISTS idx_companies_priority ON companies (priority);

-- 2. Job Sources (ATS Boards, APIs, RSS Feeds)
CREATE TABLE IF NOT EXISTS job_sources (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    company_id UUID REFERENCES companies(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    source_type VARCHAR(50) NOT NULL,
    ats_provider VARCHAR(50),
    ats_company_slug VARCHAR(255),
    board_url TEXT,
    api_endpoint TEXT,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    sync_interval_minutes INTEGER NOT NULL DEFAULT 60,
    rate_limit_per_minute INTEGER NOT NULL DEFAULT 30,
    sync_status VARCHAR(30) NOT NULL DEFAULT 'IDLE',
    last_synced_at TIMESTAMP WITH TIME ZONE,
    last_successful_sync_at TIMESTAMP WITH TIME ZONE,
    consecutive_failure_count INTEGER NOT NULL DEFAULT 0,
    last_error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_job_sources_enabled ON job_sources (is_enabled);
CREATE INDEX IF NOT EXISTS idx_job_sources_company ON job_sources (company_id);

-- 3. Raw Harvested Job Records (Staging + Expiration Tracking)
CREATE TABLE IF NOT EXISTS raw_job_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_source_id UUID NOT NULL REFERENCES job_sources(id) ON DELETE CASCADE,
    external_job_id VARCHAR(255) NOT NULL,
    external_url TEXT NOT NULL,
    title VARCHAR(500) NOT NULL,
    location VARCHAR(255),
    work_arrangement VARCHAR(30),
    employment_type VARCHAR(30),
    experience_label VARCHAR(100),
    salary_label VARCHAR(120),
    skills_csv TEXT,
    description_raw TEXT,
    raw_payload_json TEXT,
    content_hash CHAR(64) NOT NULL,
    processing_status VARCHAR(30) NOT NULL DEFAULT 'HARVESTED',
    is_active_at_source BOOLEAN NOT NULL DEFAULT TRUE,
    first_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    harvested_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (job_source_id, external_job_id)
);

CREATE INDEX IF NOT EXISTS idx_raw_jobs_source_active ON raw_job_records (job_source_id, is_active_at_source);
CREATE INDEX IF NOT EXISTS idx_raw_jobs_last_seen ON raw_job_records (last_seen_at DESC);
