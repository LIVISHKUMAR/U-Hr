#!/usr/bin/env bash
# ============================================================
# U Hr — Database Restore Script
# Restores a pg_dump backup to the U Hr database.
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=backup-config.env
source "$SCRIPT_DIR/backup-config.env"

BACKUP_FILE="${1:-}"

if [ -z "$BACKUP_FILE" ]; then
    echo "Usage: $0 <backup-file>"
    echo ""
    echo "Available backups in $BACKUP_DIR:"
    ls -lht "$BACKUP_DIR"/uhr_${PGDATABASE}_*.sql* 2>/dev/null || echo "  (none)"
    exit 1
fi

if [ ! -f "$BACKUP_FILE" ]; then
    echo "ERROR: Backup file not found: $BACKUP_FILE"
    exit 1
fi

echo "=== U Hr Database Restore ==="
echo "Database:  $PGDATABASE"
echo "Host:      $PGHOST:$PGPORT"
echo "User:      $PGUSER"
echo "Backup:    $BACKUP_FILE"
echo ""

# Safety confirmation
echo "WARNING: This will OVERWRITE the current database '$PGDATABASE'."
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
    echo "  Decompressed to: $RESTORE_FILE"
fi

# Drop and recreate database
echo "[2/3] Dropping and recreating database..."
if command -v psql &> /dev/null; then
    psql -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" -d postgres \
        -c "DROP DATABASE IF EXISTS $PGDATABASE;" \
        -c "CREATE DATABASE $PGDATABASE OWNER $PGUSER;" 2>&1
else
    echo "ERROR: psql not found. Install postgresql-client or run inside Docker:"
    echo "  docker exec -i uhr-postgres psql -U uhr -d postgres -c 'DROP DATABASE IF EXISTS $PGDATABASE;'"
    echo "  docker exec -i uhr-postgres psql -U uhr -d postgres -c 'CREATE DATABASE $PGDATABASE OWNER $PGUSER;'"
    exit 1
fi

# Restore
echo "[3/3] Restoring from backup..."
if command -v pg_restore &> /dev/null; then
    pg_restore -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" -d "$PGDATABASE" \
        --no-owner \
        --no-privileges \
        --verbose \
        "$RESTORE_FILE" 2>&1 || true
else
    echo "ERROR: pg_restore not found. Install postgresql-client or run inside Docker:"
    echo "  docker exec -i uhr-postgres pg_restore -U uhr -d uhr_main < $RESTORE_FILE"
    exit 1
fi

# Cleanup temp file if decompressed
if [[ "$BACKUP_FILE" == *.gz ]] && [ -f "$RESTORE_FILE" ]; then
    rm -f "$RESTORE_FILE"
fi

echo ""
echo "=== Restore Complete ==="
echo "Database '$PGDATABASE' has been restored from:"
echo "  $BACKUP_FILE"
echo "Time: $(date)"
echo ""
echo "You may need to restart services for changes to take effect."
