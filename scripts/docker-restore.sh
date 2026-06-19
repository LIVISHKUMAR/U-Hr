#!/usr/bin/env bash
# ============================================================
# U Hr — Docker Restore Script
# Restores a backup inside the PostgreSQL container.
# Use this when pg_restore is not installed on the host.
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=backup-config.env
source "$SCRIPT_DIR/backup-config.env"

BACKUP_FILE="${1:-}"

if [ -z "$BACKUP_FILE" ]; then
    echo "Usage: $0 <backup-file>"
    echo ""
    echo "Available backups:"
    ls -lht "$SCRIPT_DIR"/../backups/uhr_${PGDATABASE}_*.sql* 2>/dev/null || echo "  (none)"
    exit 1
fi

if [ ! -f "$BACKUP_FILE" ]; then
    echo "ERROR: Backup file not found: $BACKUP_FILE"
    exit 1
fi

echo "=== U Hr Docker Restore ==="
echo "Database:  $PGDATABASE"
echo "Container: uhr-postgres"
echo "Backup:    $BACKUP_FILE"
echo ""

read -p "Type 'RESTORE' to confirm: " CONFIRM
if [ "$CONFIRM" != "RESTORE" ]; then
    echo "Aborted."
    exit 0
fi

# Decompress if needed
RESTORE_FILE="$BACKUP_FILE"
if [[ "$BACKUP_FILE" == *.gz ]]; then
    echo "[1/3] Decompressing..."
    RESTORE_FILE="${BACKUP_FILE%.gz}"
    gunzip -c "$BACKUP_FILE" > "$RESTORE_FILE"
fi

echo "[2/3] Dropping and recreating database..."
docker exec uhr-postgres psql -U "$PGUSER" -d postgres \
    -c "DROP DATABASE IF EXISTS $PGDATABASE;" \
    -c "CREATE DATABASE $PGDATABASE OWNER $PGUSER;"

echo "[3/3] Restoring..."
docker exec -i uhr-postgres pg_restore \
    -U "$PGUSER" \
    -d "$PGDATABASE" \
    --no-owner \
    --no-privileges \
    < "$RESTORE_FILE" || true

# Cleanup temp
if [[ "$BACKUP_FILE" == *.gz ]] && [ -f "$RESTORE_FILE" ]; then
    rm -f "$RESTORE_FILE"
fi

echo ""
echo "=== Restore Complete ==="
echo "Database '$PGDATABASE' restored from: $BACKUP_FILE"
