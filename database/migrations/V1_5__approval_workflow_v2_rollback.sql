-- Rollback for V1_5__approval_workflow_v2.sql

DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'approval_requests' AND column_name = 'cancellation_reason') THEN
    ALTER TABLE approval_requests DROP COLUMN cancellation_reason;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'approval_requests' AND column_name = 'cancelled_at') THEN
    ALTER TABLE approval_requests DROP COLUMN cancelled_at;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'approval_requests' AND column_name = 'final_decision_at') THEN
    ALTER TABLE approval_requests DROP COLUMN final_decision_at;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'approval_requests' AND column_name = 'final_decision_by') THEN
    ALTER TABLE approval_requests DROP COLUMN final_decision_by;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'approval_steps' AND column_name = 'escalation_level') THEN
    ALTER TABLE approval_steps DROP COLUMN escalation_level;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'approval_steps' AND column_name = 'delegated_from_user_id') THEN
    ALTER TABLE approval_steps DROP COLUMN delegated_from_user_id;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'approval_steps' AND column_name = 'assigned_to_user_id') THEN
    ALTER TABLE approval_steps DROP COLUMN assigned_to_user_id;
  END IF;
END$$;

DROP TABLE IF EXISTS workflow_step_actions CASCADE;
DROP TABLE IF EXISTS workflow_escalations CASCADE;
DROP TABLE IF EXISTS approval_delegations CASCADE;
DROP TABLE IF EXISTS workflow_history CASCADE;

DELETE FROM feature_flags WHERE flag_key IN (
  'feature.approval.history',
  'feature.approval.delegation',
  'feature.approval.escalation'
);
