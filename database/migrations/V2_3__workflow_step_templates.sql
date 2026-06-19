-- =====================================================
-- V2_3__workflow_step_templates.sql (Phase 2.4)
-- HR-configurable workflow step templates
-- =====================================================
CREATE TABLE IF NOT EXISTS workflow_step_templates (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  workflow_key      VARCHAR(80) NOT NULL,             -- matches ApprovalWorkflow.workflowKey
  step_number       INTEGER NOT NULL,
  approver_role     VARCHAR(60) NOT NULL,
  approver_employee_id UUID,                          -- optional specific approver override
  description       TEXT,
  is_required       BOOLEAN NOT NULL DEFAULT true,
  sla_hours         INTEGER,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_wst UNIQUE (workflow_key, step_number)
);
CREATE INDEX IF NOT EXISTS idx_wst_workflow ON workflow_step_templates(workflow_key);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.approval.workflow_templates', true, 'HR-configurable workflow step templates (Phase 2.4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
