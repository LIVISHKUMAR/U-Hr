-- V3_2__succession_planning.sql
-- Succession planning and talent pipeline tables.
-- All additive; idempotent with IF NOT EXISTS.
-- Feature flags: feature.succession.core, feature.succession.readiness

CREATE TABLE IF NOT EXISTS succession_plans (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id          UUID NOT NULL,
    position_id         UUID NOT NULL,
    current_holder_id   UUID,
    priority            VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', -- LOW, MEDIUM, HIGH, CRITICAL
    status              VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- DRAFT, ACTIVE, ARCHIVED
    notes               TEXT,
    created_by          VARCHAR(100),
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_succession_plans_company ON succession_plans(company_id);
CREATE INDEX IF NOT EXISTS idx_succession_plans_position ON succession_plans(position_id);
CREATE INDEX IF NOT EXISTS idx_succession_plans_status ON succession_plans(status);

CREATE TABLE IF NOT EXISTS succession_candidates (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id             UUID NOT NULL REFERENCES succession_plans(id) ON DELETE CASCADE,
    employee_id         UUID NOT NULL,
    readiness_level     VARCHAR(30) NOT NULL DEFAULT 'NOT_READY', -- NOT_READY, DEVELOPING, READY_NOW, READY_WITH_DEV
    potential_rating    INTEGER CHECK (potential_rating BETWEEN 1 AND 5),
    performance_rating  INTEGER CHECK (performance_rating BETWEEN 1 AND 5),
    estimated_timeline  VARCHAR(100), -- e.g., "6-12 months", "1-2 years"
    development_actions TEXT, -- JSON array of development actions
    notes               TEXT,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_succession_candidates_plan ON succession_candidates(plan_id);
CREATE INDEX IF NOT EXISTS idx_succession_candidates_employee ON succession_candidates(employee_id);
CREATE INDEX IF NOT EXISTS idx_succession_candidates_readiness ON succession_candidates(readiness_level);

CREATE TABLE IF NOT EXISTS succession_review_history (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id             UUID NOT NULL REFERENCES succession_plans(id) ON DELETE CASCADE,
    reviewer_id         UUID NOT NULL,
    review_date         TIMESTAMP NOT NULL DEFAULT NOW(),
    summary             TEXT,
    decisions           TEXT, -- JSON array of decisions
    next_review_date    TIMESTAMP,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_succession_review_plan ON succession_review_history(plan_id);
CREATE INDEX IF NOT EXISTS idx_succession_review_date ON succession_review_history(review_date);

-- Feature flags
INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.succession.core', 'Enable succession planning module', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;

INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.succession.readiness', 'Enable talent readiness scoring', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;
