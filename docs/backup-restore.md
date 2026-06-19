# Backup & Restore (Phase 3.11)

Database backup scripts, restore tools, and scheduled backup via Docker.

## Scripts

All scripts are in `scripts/`:

| Script | Description |
|--------|-------------|
| `backup.sh` | Full pg_dump with gzip compression, retention cleanup |
| `restore.sh` | Drop + recreate + pg_restore from backup file |
| `backup-list.sh` | List all available backups with size/date |
| `docker-backup.sh` | Run pg_dump inside Docker container (no host pg_dump needed) |
| `docker-restore.sh` | Restore inside Docker container |
| `backup-config.env` | Configuration (host, port, user, database, retention) |

## Quick Start

### Local (pg_dump installed)

```bash
# Backup
./scripts/backup.sh

# Restore
./scripts/restore.sh ./backups/uhr_uhr_main_20260608_020000.sql.gz

# List backups
./scripts/backup-list.sh
```

### Docker (no host tools needed)

```bash
# Backup
./scripts/docker-backup.sh

# Restore
./scripts/docker-restore.sh ./backups/uhr_uhr_main_20260608_020000.sql.gz
```

### Scheduled Backups (Docker Compose)

```bash
# Start with daily backup cron
docker compose -f docker-compose.yml -f docker-compose.backup.yml up -d

# Backups run daily at 02:00 UTC
# Old backups cleaned up after 30 days (configurable)
```

## Configuration

Edit `scripts/backup-config.env`:

| Variable | Default | Description |
|----------|---------|-------------|
| `PGHOST` | localhost | PostgreSQL host |
| `PGPORT` | 5432 | PostgreSQL port |
| `PGUSER` | uhr | PostgreSQL user |
| `PGDATABASE` | uhr_main | Database name |
| `BACKUP_DIR` | ./backups | Backup storage directory |
| `BACKUP_RETENTION_DAYS` | 30 | Days to keep backups |
| `BACKUP_COMPRESSION` | gzip | Compression method |

## Backup Format

- pg_dump custom format (`--format=custom`)
- Gzip compressed (`.sql.gz`)
- Filename: `uhr_<database>_<YYYYMMDD_HHMMSS>.sql.gz`
- Includes all tables, data, sequences, indexes
- Excludes ownership/privileges (for portability)

## Restore Process

1. Decompresses `.gz` files automatically
2. Drops existing database
3. Recreates database with same owner
4. Restores from backup using `pg_restore`
5. Cleans up temporary files

**Warning**: Restore is destructive — it overwrites the entire database.

## Retention Policy

- Default: 30 days
- Configurable via `BACKUP_RETENTION_DAYS`
- Automatic cleanup on each backup run
- `find -mtime +N -delete` removes old files

## Key Decisions

- **Custom format** over plain SQL — smaller files, selective restore possible.
- **Gzip compression** — ~70% size reduction, universally supported.
- **No owner/privilege restore** — avoids conflicts when restoring to different environments.
- **Docker scripts** — use `docker exec` to run pg_dump/pg_restore inside the container, avoiding host tool installation.
- **Cron in Docker** — `docker-compose.backup.yml` adds a lightweight Alpine container with crond for scheduled backups.
- **Backup directory** is `.gitignore`d (should be added to `.gitignore`).
