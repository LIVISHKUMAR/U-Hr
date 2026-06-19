#!/usr/bin/env bash
# ============================================================
# U Hr — Docker Backup Script
# Runs pg_dump inside the PostgreSQL container.
# Use this when pg_dump is not installed on the host.
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=backup-config.env
source "$SCRIPT_DIR/backup-config.env"

TIMESTAMP="$(date +%Y%m%d_%H%M%S)"
BACKUP_DIR="${SCRIPT_DIR}/../backups"
BACKUP_FILE="$BACKUP_DIR/uhr_${PGDATABASE}_${TIMESTAMP}.sql"

echo "=== U Hr Docker Backup ==="
echo "Database:  $PGDATABASE"
echo "Container: uhr-postgres"
echo "Output:    $BACKUP_FILE"
echo ""

mkdir -p "$BACKUP_DIR"

echo "[1/2] Running pg_dump in container..."
docker exec uhr-postgres pg_dump \
    -U "$PGUSER" \
    -d "$PGDATABASE" \
    --format=custom \
    --no-owner \
    --no-privileges \
    > "$BACKUP_FILE"

echo "[2/2] Compressing..."
gzip "$BACKUP_FILE"
FINAL_FILE="${BACKUP_FILE}.gz"

FILE_SIZE=$(du -h "$FINAL_FILE" | cut -f1)
echo ""
echo "=== Backup Complete ==="
echo "File: $FINAL_FILE"
echo "Size: $FILE_SIZE"
echo "Time: $(date)"

# Cleanup old backups
DELETED=$(find "$BACKUP_DIR" -name "uhr_${PGDATABASE}_*.sql*" -type f -mtime +${BACKUP_RETENTION_DAYS} -delete -print | wc -l)
if [ "$DELETED" -gt 0 ]; then
    echo "Cleaned up $DELETED old backup(s)."
fi
