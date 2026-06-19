-- V3_6__ai_recommendations.sql
-- Rule-based AI recommendation engine tables.
-- All additive; idempotent with IF NOT EXISTS.
-- Feature flags: feature.ai.recommendations, feature.ai.insights

CREATE TABLE IF NOT EXISTS ai_recommendation_rules (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id          UUID,
    rule_name           VARCHAR(200) NOT NULL,
    rule_category       VARCHAR(50) NOT NULL, -- LEAVE, PERFORMANCE, RETENTION, TRAINING, SUCCESSION
    rule_description    TEXT,
    trigger_condition   TEXT NOT NULL, -- JSON: conditions that trigger this rule
    recommendation_text TEXT NOT NULL, -- Template with placeholders
    priority            INTEGER NOT NULL DEFAULT 5, -- 1=highest
    confidence_threshold DECIMAL(4,3) DEFAULT 0.500,
    enabled             BOOLEAN NOT NULL DEFAULT TRUE,
    created_by          VARCHAR(100),
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_ai_rules_company ON ai_recommendation_rules(company_id);
CREATE INDEX IF NOT EXISTS idx_ai_rules_category ON ai_recommendation_rules(rule_category);
CREATE INDEX IF NOT EXISTS idx_ai_rules_priority ON ai_recommendation_rules(priority);

CREATE TABLE IF NOT EXISTS ai_recommendation_logs (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rule_id             UUID NOT NULL REFERENCES ai_recommendation_rules(id) ON DELETE SET NULL,
    employee_id         UUID,
    recommendation      TEXT NOT NULL,
    confidence_score    DECIMAL(4,3),
    context_data        TEXT, -- JSON: data used to generate recommendation
    status              VARCHAR(20) NOT NULL DEFAULT 'GENERATED', -- GENERATED, ACKNOWLEDGED, DISMISSED, ACTED_UPON
    acted_at            TIMESTAMP,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_ai_logs_rule ON ai_recommendation_logs(rule_id);
CREATE INDEX IF NOT EXISTS idx_ai_logs_employee ON ai_recommendation_logs(employee_id);
CREATE INDEX IF NOT EXISTS idx_ai_logs_status ON ai_recommendation_logs(status);
CREATE INDEX IF NOT EXISTS idx_ai_logs_created ON ai_recommendation_logs(created_at);

-- ============================================================================
-- Seed basic recommendation rules
-- ============================================================================
INSERT INTO ai_recommendation_rules (rule_name, rule_category, rule_description, trigger_condition, recommendation_text, priority)
VALUES
    ('High Absence Alert', 'LEAVE', 'Flag employees with unusually high absence rate',
     '{"metric": "absence_rate", "operator": ">", "threshold": 0.15, "period_months": 3}',
     'Employee {employee_name} has an absence rate of {absence_rate}% in the last 3 months. Consider scheduling a wellness check.', 1),
    ('Performance Decline', 'PERFORMANCE', 'Detect declining performance trend',
     '{"metric": "performance_score_trend", "operator": "declining", "periods": 2}',
     'Employee {employee_name} has shown a declining performance trend over {periods} review cycles. Recommend a development plan.', 2),
    ('Flight Risk', 'RETENTION', 'Identify employees at risk of leaving',
     '{"signals": ["low_engagement", "no_promotion_3y", "market_salary_gap"], "min_signals": 2}',
     'Employee {employee_name} matches {signal_count} retention risk signals. Recommend a stay conversation.', 1),
    ('Training Overdue', 'TRAINING', 'Flag overdue mandatory training',
     '{"metric": "overdue_training_count", "operator": ">", "threshold": 0}',
     'Employee {employee_name} has {overdue_count} overdue training modules. Please complete them by the deadline.', 3),
    ('Succession Gap', 'SUCCESSION', 'Identify critical positions without succession candidates',
     '{"metric": "succession_coverage", "operator": "<", "threshold": 1.0}',
     'Position {position_name} has no succession candidates. Recommend identifying and developing potential successors.', 2)
ON CONFLICT DO NOTHING;

-- Feature flags
INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.ai.recommendations', 'Enable rule-based AI recommendation engine', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;

INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.ai.insights', 'Enable AI-powered workforce insights', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;
