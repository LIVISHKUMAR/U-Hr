#!/usr/bin/env bash
# ============================================================
# U Hr — Database Backup Script
# Creates a timestamped pg_dump of the U Hr database.
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=backup-config.env
source "$SCRIPT_DIR/backup-config.env"

TIMESTAMP="$(date +%Y%m%d_%H%M%S)"
BACKUP_FILE="$BACKUP_DIR/uhr_${PGDATABASE}_${TIMESTAMP}.sql"
BACKUP_FILE_GZ="${BACKUP_FILE}.gz"

echo "=== U Hr Database Backup ==="
echo "Database:  $PGDATABASE"
echo "Host:      $PGHOST:$PGPORT"
echo "User:      $PGUSER"
echo "Output:    $BACKUP_FILE"
echo ""

# Ensure backup directory exists
mkdir -p "$BACKUP_DIR"

# Run pg_dump
echo "[1/3] Dumping database..."
if command -v pg_dump &> /dev/null; then
    pg_dump -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" -d "$PGDATABASE" \
        --format=custom \
        --no-owner \
        --no-privileges \
        --verbose \
        -f "$BACKUP_FILE" 2>&1
else
    echo "ERROR: pg_dump not found. Install postgresql-client or run inside Docker:"
    echo "  docker exec uhr-postgres pg_dump -U uhr uhr_main > $BACKUP_FILE"
    exit 1
fi

echo "[2/3] Compressing..."
if [ "$BACKUP_COMPRESSION" = "gzip" ]; then
    gzip "$BACKUP_FILE"
    FINAL_FILE="$BACKUP_FILE_GZ"
    echo "  Compressed: $FINAL_FILE"
else
    FINAL_FILE="$BACKUP_FILE"
    echo "  No compression applied"
fi

# Calculate size
FILE_SIZE=$(du -h "$FINAL_FILE" | cut -f1)
echo "[3/3] Backup complete!"
echo ""
echo "=== Backup Summary ==="
echo "File: $FINAL_FILE"
echo "Size: $FILE_SIZE"
echo "Time: $(date)"
echo ""

# Cleanup old backups
if [ -d "$BACKUP_DIR" ]; then
    DELETED=$(find "$BACKUP_DIR" -name "uhr_${PGDATABASE}_*.sql*" -type f -mtime +${BACKUP_RETENTION_DAYS} -delete -print | wc -l)
    if [ "$DELETED" -gt 0 ]; then
        echo "Cleaned up $DELETED backup(s) older than ${BACKUP_RETENTION_DAYS} days."
    fi
fi

echo "Done."
