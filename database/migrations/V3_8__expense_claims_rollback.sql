DROP TABLE IF EXISTS expense_claim_attachments;
DROP TABLE IF EXISTS expense_claims;
DELETE FROM feature_flags WHERE flag_key = 'feature.expense.claims';
