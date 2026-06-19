#!/usr/bin/env bash
# init-vault.sh — Initialize Vault and seed U HR secrets.
# Run after: docker compose -f docker-compose.yml -f docker-compose.vault.yml up -d vault
set -euo pipefail

export VAULT_ADDR='http://127.0.0.1:8200'

echo "==> Checking Vault status..."
if vault status -format=json | grep -q '"initialized":true'; then
  echo "Vault already initialized."
else
  echo "==> Initializing Vault..."
  vault operator init -key-shares=1 -key-threshold=1 -format=json > vault-init-keys.json
  echo "Keys saved to vault-init-keys.json — KEEP THIS FILE SAFE!"
fi

echo "==> Unsealing Vault..."
UNSEAL_KEY=$(jq -r '.unseal_keys_b64[0]' vault-init-keys.json 2>/dev/null || echo "")
ROOT_TOKEN=$(jq -r '.root_token' vault-init-keys.json 2>/dev/null || echo "")
if [ -n "$UNSEAL_KEY" ]; then
  vault operator unseal "$UNSEAL_KEY"
fi

if [ -n "$ROOT_TOKEN" ]; then
  export VAULT_TOKEN="$ROOT_TOKEN"
fi

echo "==> Enabling KV secrets engine..."
vault secrets enable -path=uhr kv-v2 2>/dev/null || true

echo "==> Seeding U HR secrets..."
vault kv put uhr/postgres \
  username="${POSTGRES_USER:-uhr}" \
  password="${POSTGRES_PASSWORD:-uhr_pass}" \
  host="postgres" \
  port="5432" \
  database="${POSTGRES_DB:-uhr_main}"

vault kv put uhr/jwt \
  secret="${JWT_SECRET:-change-me-to-a-random-64-char-string-in-production}"

vault kv put uhr/smtp \
  host="${SMTP_HOST:-smtp.gmail.com}" \
  port="${SMTP_PORT:-587}" \
  username="${SMTP_USERNAME:-}" \
  password="${SMTP_PASSWORD:-}"

vault kv put uhr/redis \
  host="redis" \
  port="6379"

echo "==> Vault initialization complete."
echo "    UI: http://localhost:8200/ui"
echo "    Root token saved in vault-init-keys.json"
