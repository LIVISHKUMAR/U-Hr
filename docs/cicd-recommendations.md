# U Hr — CI/CD Recommendations

## GitHub Actions Pipeline (Recommended)

### Pipeline Stages

```
Push to main → Lint → Build → Test → Security Scan → Build Docker → Deploy to Staging → Smoke Test → Deploy to Production
```

### Stage 1: Lint & Code Quality
```yaml
- Run `mvn checkstyle:check` for Java services
- Run `npm run lint` for frontend
- Run `npm run typecheck` for TypeScript
- SonarQube analysis (optional)
```

### Stage 2: Build & Test
```yaml
- Maven build with `mvn clean verify -DskipTests=false`
- Frontend build with `npm run build`
- Run unit tests: `mvn test`
- Integration tests against testcontainers (PostgreSQL + Redis)
```

### Stage 3: Security Scan
```yaml
- OWASP dependency-check: `mvn org.owasp:dependency-check-maven:check`
- Docker image scan: `trivy image uhr-service:latest`
- SAST with Semgrep or CodeQL
- Secret scanning with gitleaks
```

### Stage 4: Docker Build & Push
```yaml
- Multi-stage builds (already configured in Dockerfiles)
- Tag: git-sha, latest
- Push to container registry (ECR/GCR/DockerHub)
- Sign images with cosign (optional)
```

### Stage 5: Deploy
```yaml
# Staging
- kubectl apply -k k8s/overlays/staging/
- Wait for rollout: kubectl rollout status deployment/api-gateway -n staging

# Production (manual approval gate)
- kubectl apply -k k8s/overlays/production/
- Blue-green or canary deployment
- Automated rollback on health check failure
```

### Stage 6: Post-Deploy Validation
```yaml
- Health check all services: curl http://gateway/actuator/health
- Run smoke tests: login, create employee, check attendance
- Notify Slack on success/failure
```

---

## Environment Strategy

| Environment | Branch | Auto-Deploy | Data |
|------------|--------|-------------|------|
| Development | feature/* | No | Seed data |
| Staging | develop | Yes | Anonymized prod clone |
| Production | main | Manual approval | Real data |

---

## Recommended Tools

| Purpose | Tool | Cost |
|---------|------|------|
| CI/CD | GitHub Actions | Free for public repos |
| Container Registry | AWS ECR / DockerHub | Pay per storage |
| Image Scanning | Trivy | Free / open-source |
| Secret Scanning | gitleaks | Free / open-source |
| SAST | CodeQL / Semgrep | Free for public repos |
| Deployment | ArgoCD (GitOps) | Free / open-source |
| Monitoring | Prometheus + Grafana | Free / open-source |
| Logging | Grafana Loki | Free / open-source |

---

*Generated as part of U Hr Production Transformation.*
