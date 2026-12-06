-- =====================================================================
-- Flyway Migration: V3__google_oauth_provider.sql
-- Description: Support federated OAuth2 providers (Google) on users table
-- =====================================================================

ALTER TABLE users
    ALTER COLUMN password_hash DROP NOT NULL;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS auth_provider VARCHAR(30) NOT NULL DEFAULT 'LOCAL',
    ADD COLUMN IF NOT EXISTS provider_subject_id VARCHAR(255);

CREATE UNIQUE INDEX IF NOT EXISTS idx_users_provider_subject
    ON users (auth_provider, provider_subject_id)
    WHERE provider_subject_id IS NOT NULL;
