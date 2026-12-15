-- =====================================================================
-- Flyway Migration: V7__offcampus_and_hackathon_tracks.sql
-- Description: Adds hiring_track (REGULAR, OFF_CAMPUS, HACKATHON)
--              to canonical jobs for mass-hiring & hackathon programs.
-- =====================================================================

ALTER TABLE jobs
    ADD COLUMN IF NOT EXISTS hiring_track VARCHAR(30) NOT NULL DEFAULT 'REGULAR';

CREATE INDEX IF NOT EXISTS idx_jobs_hiring_track ON jobs (hiring_track);
