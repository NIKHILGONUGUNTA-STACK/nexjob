-- =====================================================================
-- Flyway Migration: V8__india_scope_and_program_status.sql
-- Description: Adds program_status (LIVE / NOT_STARTED) and
--              tentative_window for Off-Campus & Hackathon tracking.
-- =====================================================================

ALTER TABLE jobs
    ADD COLUMN IF NOT EXISTS program_status VARCHAR(30),
    ADD COLUMN IF NOT EXISTS tentative_window VARCHAR(120);
