-- V3_3__engagement_surveys.sql
-- Employee engagement surveys and pulse checks.
-- All additive; idempotent with IF NOT EXISTS.
-- Feature flags: feature.engagement.surveys, feature.engagement.pulse

CREATE TABLE IF NOT EXISTS engagement_surveys (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id          UUID NOT NULL,
    title               VARCHAR(200) NOT NULL,
    description         TEXT,
    survey_type         VARCHAR(30) NOT NULL DEFAULT 'ANNUAL', -- ANNUAL, QUARTERLY, PULSE, CUSTOM
    status              VARCHAR(30) NOT NULL DEFAULT 'DRAFT', -- DRAFT, ACTIVE, CLOSED, ANALYZED
    anonymous           BOOLEAN NOT NULL DEFAULT TRUE,
    start_date          TIMESTAMP,
    end_date            TIMESTAMP,
    created_by          VARCHAR(100),
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_engagement_surveys_company ON engagement_surveys(company_id);
CREATE INDEX IF NOT EXISTS idx_engagement_surveys_status ON engagement_surveys(status);
CREATE INDEX IF NOT EXISTS idx_engagement_surveys_type ON engagement_surveys(survey_type);

CREATE TABLE IF NOT EXISTS survey_questions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    survey_id           UUID NOT NULL REFERENCES engagement_surveys(id) ON DELETE CASCADE,
    question_text       TEXT NOT NULL,
    question_type       VARCHAR(30) NOT NULL DEFAULT 'SCALE', -- SCALE, MULTIPLE_CHOICE, OPEN_ENDED, YES_NO
    options             TEXT, -- JSON array for MULTIPLE_CHOICE options
    scale_min           INTEGER DEFAULT 1,
    scale_max           INTEGER DEFAULT 5,
    is_required         BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order          INTEGER NOT NULL DEFAULT 0,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_survey_questions_survey ON survey_questions(survey_id);

CREATE TABLE IF NOT EXISTS survey_responses (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    survey_id           UUID NOT NULL REFERENCES engagement_surveys(id) ON DELETE CASCADE,
    employee_id         UUID, -- NULL if anonymous
    submitted_at        TIMESTAMP NOT NULL DEFAULT NOW(),
    is_complete         BOOLEAN NOT NULL DEFAULT FALSE,
    completion_time_sec INTEGER
);

CREATE INDEX IF NOT EXISTS idx_survey_responses_survey ON survey_responses(survey_id);
CREATE INDEX IF NOT EXISTS idx_survey_responses_employee ON survey_responses(employee_id);

CREATE TABLE IF NOT EXISTS survey_answers (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    response_id         UUID NOT NULL REFERENCES survey_responses(id) ON DELETE CASCADE,
    question_id         UUID NOT NULL REFERENCES survey_questions(id) ON DELETE CASCADE,
    answer_text         TEXT,
    answer_numeric      INTEGER,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_survey_answers_response ON survey_answers(response_id);
CREATE INDEX IF NOT EXISTS idx_survey_answers_question ON survey_answers(question_id);

-- Feature flags
INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.engagement.surveys', 'Enable engagement survey module', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;

INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.engagement.pulse', 'Enable pulse survey (quick check-ins)', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;
