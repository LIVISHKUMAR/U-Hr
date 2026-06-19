# Integrations Module (Phase 3.7)

Webhook subscriptions, API key management, ERP export, and payroll CSV export.

## Feature Flags

| Flag | Default | Description |
|------|---------|-------------|
| `feature.integrations` | true | Integration features (Phase 3.7). |
| `feature.integrations.webhooks` | true | Webhook event notifications. |
| `feature.integrations.api_keys` | true | API key management. |
| `feature.integrations.erp` | true | ERP export stub. |

## Database Schema

New tables in `V2_11__integrations.sql`:

- **webhook_subscriptions** – URL + event types per company.
- **webhook_events** – Dispatch log per subscription.
- **api_keys** – Hashed API keys with prefix, scopes, expiry.

## REST API

Base path: `/api/v1/integrations`

### Webhook Subscriptions

| Method | Path | Description |
|--------|------|-------------|
| GET | `/webhooks?companyId=` | List active webhooks |
| GET | `/webhooks/{id}` | Get one webhook |
| POST | `/webhooks` | Create webhook (returns secret) |
| PUT | `/webhooks/{id}` | Update webhook |
| DELETE | `/webhooks/{id}` | Delete webhook |

### Webhook Events

| Method | Path | Description |
|--------|------|-------------|
| GET | `/webhooks/{subscriptionId}/events` | List events |
| POST | `/webhooks/{subscriptionId}/dispatch?eventType=&payload=` | Dispatch event (stub: instant DELIVERED) |
| POST | `/webhooks/events/{eventId}/retry` | Retry failed event |

### API Keys

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api-keys?companyId=` | List active keys |
| GET | `/api-keys/{id}` | Get one key |
| POST | `/api-keys` | Generate key (returns raw key once) |
| DELETE | `/api-keys/{id}` | Revoke key |
| POST | `/api-keys/validate` | Validate key `{ "key": "..." }` |

### ERP Export

| Method | Path | Description |
|--------|------|-------------|
| GET | `/erp/export?companyId=&format=json` | Export stub |

### Payroll CSV Export

| Method | Path | Description |
|--------|------|-------------|
| GET | `/payroll/export-csv?companyId=&month=&year=` | Download CSV |

## Frontend

### Pages

- `/integrations` – IntegrationsPage with 4 tabs:
  - **Webhooks** – CRUD table, events drawer, create modal.
  - **API Keys** – Generate/revoke, raw key shown once on creation.
  - **ERP** – Format selector + export stub with JSON preview.
  - **Payroll Export** – Month/year selector, CSV download.

### Hooks (`useIntegrations.ts`)

- `useWebhooks(companyId)` – CRUD + list.
- `useWebhookEvents(subscriptionId)` – List + dispatch + retry.
- `useApiKeys(companyId)` – CRUD + revoke.
- `useErpExport()` – Export stub.
- `usePayrollExport()` – CSV download via blob.

## Key Decisions

- **Webhook dispatch is a stub** – events are marked DELIVERED immediately. Real HTTP POST to subscriber URL deferred to production hardening.
- **API keys are SHA-256 hashed** – raw key is shown only on creation. `key_prefix` (first 8 chars) is stored in clear for identification.
- **ERP export is a stub** – returns a JSON placeholder. Actual SAP/Oracle/Tally integration requires custom mapping.
- **Payroll CSV** is a minimal stub — real data would query `PayrollRun` via a cross-service call.
- Entities live in `employee-service` (shared entity home).
