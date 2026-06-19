-- =====================================================
-- V2_6__recruitment_enhancements.sql (Phase 3.1)
-- Enhanced recruitment pipeline + job postings
-- =====================================================

-- Public-facing job posting derived from a requisition
CREATE TABLE IF NOT EXISTS job_postings (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  requisition_id    UUID NOT NULL,                   -- FK omitted: cross-service reference
  title             VARCHAR(200) NOT NULL,
  description       TEXT,
  location          VARCHAR(120),
  employment_type   VARCHAR(30) DEFAULT 'FULL_TIME', -- FULL_TIME | PART_TIME | CONTRACT | INTERNSHIP
  salary_min        NUMERIC(12,2),
  salary_max        NUMERIC(12,2),
  currency          VARCHAR(3) DEFAULT 'INR',
  is_remote         BOOLEAN DEFAULT false,
  application_deadline DATE,
  status            VARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- DRAFT | PUBLISHED | CLOSED | ARCHIVED
  published_at      TIMESTAMP,
  closed_at         TIMESTAMP,
  company_id        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_jp_status CHECK (status IN ('DRAFT','PUBLISHED','CLOSED','ARCHIVED'))
);
CREATE INDEX IF NOT EXISTS idx_jp_status    ON job_postings(status);
CREATE INDEX IF NOT EXISTS idx_jp_company   ON job_postings(company_id);

-- Candidate pipeline progression (stage-by-stage tracking)
CREATE TABLE IF NOT EXISTS candidate_pipelines (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  candidate_id      UUID NOT NULL,
  requisition_id    UUID NOT NULL,
  stage             VARCHAR(40) NOT NULL,            -- APPLIED | SCREENING | SHORTLISTED | INTERVIEW | OFFER | HIRED | REJECTED
  stage_order       INTEGER NOT NULL DEFAULT 0,
  entered_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  exited_at         TIMESTAMP,
  duration_hours    NUMERIC(8,2),
  decision          VARCHAR(30),                     -- PROCEED | REJECT | HOLD
  decided_by        UUID,
  feedback          TEXT,
  metadata          JSONB,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_cp UNIQUE (candidate_id, requisition_id, stage)
);
CREATE INDEX IF NOT EXISTS idx_cp_candidate ON candidate_pipelines(candidate_id, entered_at DESC);
CREATE INDEX IF NOT EXISTS idx_cp_req       ON candidate_pipelines(requisition_id, stage);

-- Offer letters
CREATE TABLE IF NOT EXISTS offer_letters (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  candidate_id      UUID NOT NULL,
  requisition_id    UUID NOT NULL,
  offered_position  VARCHAR(200) NOT NULL,
  offered_salary    NUMERIC(12,2),
  currency          VARCHAR(3) DEFAULT 'INR',
  joining_date      DATE,
  valid_until       DATE,
  status            VARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- DRAFT | SENT | ACCEPTED | REJECTED | EXPIRED | WITHDRAWN
  sent_at           TIMESTAMP,
  responded_at      TIMESTAMP,
  signed_path       TEXT,
  notes             TEXT,
  company_id        UUID,
  created_by        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_ol_status CHECK (status IN ('DRAFT','SENT','ACCEPTED','REJECTED','EXPIRED','WITHDRAWN'))
);
CREATE INDEX IF NOT EXISTS idx_ol_candidate ON offer_letters(candidate_id);
CREATE INDEX IF NOT EXISTS idx_ol_status    ON offer_letters(status);

-- Feature flags
INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.recruitment.pipeline',  true, 'Candidate pipeline tracking + stage progression (Phase 3.1).', 'GLOBAL'),
  ('feature.recruitment.postings',  true, 'Job postings management (Phase 3.1).', 'GLOBAL'),
  ('feature.recruitment.offers',    true, 'Offer letter generation + tracking (Phase 3.1).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
