#!/usr/bin/env bash
# ============================================================
# U Hr — List Available Backups
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=backup-config.env
source "$SCRIPT_DIR/backup-config.env"

echo "=== U Hr Backups ==="
echo "Directory: $BACKUP_DIR"
echo "Retention: ${BACKUP_RETENTION_DAYS} days"
echo ""

if [ ! -d "$BACKUP_DIR" ]; then
    echo "No backups directory found."
    exit 0
fi

BACKUPS=($(ls -1t "$BACKUP_DIR"/uhr_${PGDATABASE}_*.sql* 2>/dev/null))

if [ ${#BACKUPS[@]} -eq 0 ]; then
    echo "No backups found."
    exit 0
fi

echo "Found ${#BACKUPS[@]} backup(s):"
echo ""

TOTAL_SIZE=0
for f in "${BACKUPS[@]}"; do
    fname=$(basename "$f")
    fsize=$(du -h "$f" | cut -f1)
    fdate=$(stat -c %y "$f" 2>/dev/null || stat -f %Sm "$f" 2>/dev/null)
    echo "  $fname"
    echo "    Size: $fsize | Date: $fdate"
done

echo ""
echo "Total: $(du -sh "$BACKUP_DIR" | cut -f1)"
