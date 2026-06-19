-- =====================================================================
-- Phase 1.5 — Approval Workflow Foundation Extensions
-- Adds:
--   * workflow_history           – append-only audit trail per request
--   * approval_delegations       – "X is out, route approvals to Y"
--   * workflow_escalations       – SLA breach tracking
--   * workflow_step_actions      – explicit comment / history on a step
--   * workflow_templates_v2      – multi-step template model (idempotent guard)
--   * workflow_template_steps    – ordered steps with approver type/role/user
-- Additive + idempotent.
-- =====================================================================

CREATE TABLE IF NOT EXISTS workflow_history (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  approval_request_id UUID NOT NULL REFERENCES approval_requests(id) ON DELETE CASCADE,
  step_id           UUID REFERENCES approval_steps(id) ON DELETE SET NULL,
  event_type        VARCHAR(40) NOT NULL,
  actor_id          UUID,
  actor_name        VARCHAR(150),
  actor_role        VARCHAR(80),
  from_status       VARCHAR(30),
  to_status         VARCHAR(30),
  comment           TEXT,
  metadata          JSONB,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_workflow_event_type CHECK (event_type IN (
    'CREATED','SUBMITTED','STEP_PENDING','STEP_APPROVED','STEP_REJECTED',
    'STEP_CANCELLED','DELEGATED','ESCALATED','COMMENT_ADDED','COMPLETED'
  ))
);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_req  ON workflow_history(approval_request_id);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_step ON workflow_history(step_id);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_type ON workflow_history(event_type);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_time ON workflow_history(created_at DESC);

CREATE TABLE IF NOT EXISTS approval_delegations (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  delegator_id      UUID NOT NULL,
  delegate_id       UUID NOT NULL,
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  workflow_key      VARCHAR(80),
  effective_from    DATE NOT NULL,
  effective_to      DATE NOT NULL,
  reason            TEXT,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_delegation_range CHECK (effective_to >= effective_from)
);
CREATE INDEX IF NOT EXISTS idx_delegation_delegator ON approval_delegations(delegator_id);
CREATE INDEX IF NOT EXISTS idx_delegation_delegate  ON approval_delegations(delegate_id);
CREATE INDEX IF NOT EXISTS idx_delegation_active    ON approval_delegations(is_active, effective_from, effective_to);
CREATE INDEX IF NOT EXISTS idx_delegation_workflow  ON approval_delegations(workflow_key);

CREATE TABLE IF NOT EXISTS workflow_escalations (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  approval_request_id UUID NOT NULL REFERENCES approval_requests(id) ON DELETE CASCADE,
  step_id           UUID REFERENCES approval_steps(id) ON DELETE SET NULL,
  escalated_to_role VARCHAR(80) NOT NULL,
  escalated_to_user UUID,
  reason            VARCHAR(255) NOT NULL,
  escalated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  resolved_at       TIMESTAMP,
  resolution        VARCHAR(40)
);
CREATE INDEX IF NOT EXISTS idx_workflow_esc_req   ON workflow_escalations(approval_request_id);
CREATE INDEX IF NOT EXISTS idx_workflow_esc_time  ON workflow_escalations(escalated_at DESC);
CREATE INDEX IF NOT EXISTS idx_workflow_esc_open  ON workflow_escalations(resolved_at) WHERE resolved_at IS NULL;

CREATE TABLE IF NOT EXISTS workflow_step_actions (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  step_id           UUID NOT NULL REFERENCES approval_steps(id) ON DELETE CASCADE,
  actor_id          UUID,
  actor_name        VARCHAR(150),
  action            VARCHAR(40) NOT NULL,
  comment           TEXT,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_step_actions_step ON workflow_step_actions(step_id);
CREATE INDEX IF NOT EXISTS idx_step_actions_time ON workflow_step_actions(created_at DESC);

-- Extend approval_steps with delegation + reassignment tracking
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_steps' AND column_name = 'assigned_to_user_id') THEN
    ALTER TABLE approval_steps ADD COLUMN assigned_to_user_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_steps' AND column_name = 'delegated_from_user_id') THEN
    ALTER TABLE approval_steps ADD COLUMN delegated_from_user_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_steps' AND column_name = 'escalation_level') THEN
    ALTER TABLE approval_steps ADD COLUMN escalation_level INTEGER NOT NULL DEFAULT 0;
  END IF;
END$$;

-- Extend approval_requests with delegation + final-decision metadata
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'final_decision_by') THEN
    ALTER TABLE approval_requests ADD COLUMN final_decision_by UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'final_decision_at') THEN
    ALTER TABLE approval_requests ADD COLUMN final_decision_at TIMESTAMP;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'cancelled_at') THEN
    ALTER TABLE approval_requests ADD COLUMN cancelled_at TIMESTAMP;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'cancellation_reason') THEN
    ALTER TABLE approval_requests ADD COLUMN cancellation_reason TEXT;
  END IF;
END$$;

-- Feature flag for 1.5
INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.approval.history',    true,  'Persist workflow_history and step actions (Phase 1.5).', 'GLOBAL'),
  ('feature.approval.delegation', true,  'Allow approvers to delegate to another user (Phase 1.5).', 'GLOBAL'),
  ('feature.approval.escalation', false, 'Run scheduled SLA escalation job (Phase 1.5).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
