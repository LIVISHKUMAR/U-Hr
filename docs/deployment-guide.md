# U Hr — Deployment Guide

## Prerequisites

- **Docker** 24+ & Docker Compose v2
- **Python** 3.10+ (for project_manager.py)
- **Java** 21+ (for local dev without Docker)
- **Node.js** 20+ (for frontend dev without Docker)

## Quick Start (Docker)

```bash
# 1. Clone and configure
cd U_hr
cp .env.example .env   # Edit with your values

# 2. Start everything
python project_manager.py start
# Or directly:
docker-compose up -d

# 3. Open browser
# Frontend: http://localhost:3040
# API Gateway: http://localhost:8080
# Eureka Dashboard: http://localhost:8761

# 4. Login
# Username: admin@uhr
# Password: admin123
```

## Environment Variables

All configuration is managed via the `.env` file (never commit this to git).

| Variable | Default | Description |
|----------|---------|-------------|
| POSTGRES_HOST | postgres | Database hostname |
| POSTGRES_PORT | 5432 | Database port |
| POSTGRES_DB | uhr_main | Database name |
| POSTGRES_USER | uhr | Database username |
| POSTGRES_PASSWORD | uhr_pass | Database password |
| JWT_SECRET | (change me) | JWT signing secret (min 32 bytes) |
| ADMIN_USERNAME | admin@uhr | Bootstrap admin username |
| ADMIN_PASSWORD | admin123 | Bootstrap admin password |
| JAVA_OPTS | -Xms256m -Xmx512m | JVM memory settings |
| API_GATEWAY_PORT | 8080 | Gateway port |
| RATE_LIMIT_CAPACITY | 100 | Requests/sec rate limit |

## Project Manager Commands

```bash
python project_manager.py start          # Start all services
python project_manager.py stop           # Stop all services
python project_manager.py restart        # Restart all services
python project_manager.py status         # Show service status
python project_manager.py health         # Health check all services
python project_manager.py logs auth      # View auth-service logs
python project_manager.py build          # Build all Docker images
python project_manager.py monitor        # Real-time resource usage
python project_manager.py clean          # Remove containers + volumes
python project_manager.py dev            # Start in dev mode
python project_manager.py prod           # Start in production mode
```

## Local Development (Without Docker)

```bash
# 1. Start PostgreSQL (must be running on port 5432)
psql -U uhr -d uhr_main -f database/schema.sql

# 2. Start Eureka
cd services/eureka-server && mvn spring-boot:run

# 3. Start Auth Service
cd services/auth-service && mvn spring-boot:run

# 4. Start Employee Service
cd services/employee-service && mvn spring-boot:run

# 5. Start Web App
cd packages/web && npm install && npm run dev
```

## Production Deployment

### Environment Setup
1. Set strong JWT_SECRET (64+ random characters)
2. Set strong POSTGRES_PASSWORD
3. Set ADMIN_PASSWORD to a secure value
4. Disable SMTP defaults if not needed

### Kubernetes (see k8s/ directory)
```bash
kubectl apply -f k8s/00-namespaces.yaml
kubectl apply -f k8s/01-postgres.yaml
kubectl apply -f k8s/02-redis.yaml
kubectl apply -f k8s/03-employee-service.yaml
kubectl apply -f k8s/04-api-gateway.yaml
kubectl apply -f k8s/05-web.yaml
# ... apply remaining service manifests
```

## Troubleshooting

| Problem | Solution |
|---------|----------|
| Services show 503 | Eureka hasn't registered services yet; wait 60s |
| PostgreSQL connection refused | Check `docker-compose up postgres` first |
| JWT validation fails | Ensure all services share the same JWT_SECRET |
| Out of memory | Increase JAVA_OPTS `-Xmx` value |
| Port conflict | Change ports in `.env` or `docker-compose.yml` |
