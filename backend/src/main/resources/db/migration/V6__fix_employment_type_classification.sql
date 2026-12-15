-- =====================================================================
-- Flyway Migration: V6__fix_employment_type_classification.sql
-- Description: Reclassify jobs incorrectly tagged as INTERNSHIP due to
--              substring matching ("internal", "international") or
--              senior/multi-year experience roles.
-- =====================================================================

UPDATE jobs
SET employment_type = 'FULL_TIME',
    updated_at = CURRENT_TIMESTAMP
WHERE employment_type = 'INTERNSHIP'
  AND (
      title ~* '\m(senior|sr|staff|principal|lead|manager|director|vp|head|architect|iii|iv|v)\M'
      OR experience_label ~* '\m([2-9]|[1-9][0-9]+)\s*\+?\s*(years?|yrs?)\M'
      OR title !~* '\m(intern|internship|co-op|coop|apprentice|apprenticeship|trainee)\M'
  );

UPDATE raw_job_records
SET employment_type = 'FULL_TIME'
WHERE employment_type = 'INTERNSHIP'
  AND (
      title ~* '\m(senior|sr|staff|principal|lead|manager|director|vp|head|architect|iii|iv|v)\M'
      OR experience_label ~* '\m([2-9]|[1-9][0-9]+)\s*\+?\s*(years?|yrs?)\M'
      OR title !~* '\m(intern|internship|co-op|coop|apprentice|apprenticeship|trainee)\M'
  );
