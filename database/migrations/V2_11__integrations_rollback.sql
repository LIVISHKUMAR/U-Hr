-- V2_11__integrations_rollback.sql
DROP TABLE IF EXISTS webhook_events;
DROP TABLE IF EXISTS webhook_subscriptions;
DROP TABLE IF EXISTS api_keys;
DELETE FROM feature_flags WHERE key IN ('feature.integrations','feature.integrations.webhooks','feature.integrations.api_keys','feature.integrations.erp');
