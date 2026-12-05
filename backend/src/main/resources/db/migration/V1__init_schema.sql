-- =====================================================================
-- Flyway Migration: V1__init_schema.sql
-- Description: System initialization, extensions, and baseline metadata
-- =====================================================================

-- 1. Enable standard cryptographic and UUID extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 2. Attempt vector extension (pgvector)
DO $$
BEGIN
    CREATE EXTENSION IF NOT EXISTS "vector";
EXCEPTION
    WHEN OTHERS THEN
        RAISE NOTICE 'vector extension not available on this database image, skipping';
END
$$;

-- 3. System Metadata Table (Tracking baseline schema and platform state)
CREATE TABLE IF NOT EXISTS system_metadata (
    id VARCHAR(64) PRIMARY KEY,
    metadata_value TEXT NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

INSERT INTO system_metadata (id, metadata_value)
VALUES ('nexjob.schema.version', '1.0.0'),
       ('nexjob.dual_system.status', 'INITIALIZED')
ON CONFLICT (id) DO UPDATE SET metadata_value = EXCLUDED.metadata_value, updated_at = CURRENT_TIMESTAMP;
