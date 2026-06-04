# U Hr — Infrastructure Recommendations

## Current State
- Docker Compose for local development (17 services + infrastructure)
- Kubernetes manifests (partial, ~12 services)
- No CI/CD pipeline
- No monitoring/observability stack

## Recommended Production Architecture

### Cloud Provider: AWS (recommended) or Azure

```
                    ┌─────────────┐
                    │  CloudFront  │ (CDN for frontend)
                    │  + WAF       │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │  ALB / NLB  │ (Load Balancer)
                    └──────┬──────┘
                           │
              ┌────────────▼────────────┐
              │     EKS Cluster          │
              │  (Kubernetes 1.28+)      │
              │                          │
              │  ┌────────────────────┐  │
              │  │  Ingress Controller │  │
              │  │  (nginx/traefik)    │  │
              │  └─────────┬──────────┘  │
              │            │             │
              │  ┌─────────▼──────────┐  │
              │  │  Service Mesh      │  │
              │  │  (Istio optional)   │  │
              │  └─────────┬──────────┘  │
              │            │             │
              │  ┌─────────▼──────────┐  │
              │  │  17 Microservices   │  │
              │  │  (HPA: 2-10 pods)   │  │
              │  └─────────┬──────────┘  │
              │            │             │
              └────────────┼────────────┘
                           │
         ┌─────────────────┼─────────────────┐
         │                 │                 │
   ┌─────▼─────┐    ┌─────▼─────┐    ┌─────▼─────┐
   │ RDS        │    │ ElastiCache│    │ MSK        │
   │ PostgreSQL │    │ Redis 7    │    │ Kafka      │
   │ Multi-AZ   │    │ Cluster    │    │ Cluster    │
   └───────────┘    └───────────┘    └───────────┘
```

## Key Recommendations

### 1. Container Registry
Use **AWS ECR** for private container images with lifecycle policies to clean old images.

### 2. Secrets Management
- Move from `.env` files to **AWS Secrets Manager** or **HashiCorp Vault**
- Use Kubernetes External Secrets Operator to sync vault → K8s secrets
- Rotate JWT secrets quarterly

### 3. Monitoring Stack
```
Prometheus → Grafana (dashboards)
Loki → Grafana (logs)
Tempo → Grafana (distributed tracing)
AlertManager → Slack/PagerDuty (alerts)
```

### 4. Logging
- Centralized logging with **Grafana Loki** or **ELK Stack**
- Structured JSON logging from all Spring Boot services
- Log retention: 30 days hot, 90 days cold

### 5. Backup Strategy
| Component | Method | Frequency | Retention |
|-----------|--------|-----------|-----------|
| PostgreSQL | pg_dump + S3 | Daily | 30 days |
| Redis | RDB snapshots | Hourly | 7 days |
| Kafka | Topic snapshots | Daily | 7 days |
| Container images | ECR lifecycle | On push | Last 10 tags |

### 6. Cost Optimization (AWS)
| Service | Recommendation | Est. Monthly |
|---------|---------------|-------------|
| EKS | t3.large nodes × 3 (auto-scaling) | ~$300 |
| RDS | db.r6g.large Multi-AZ | ~$500 |
| ElastiCache | cache.r6g.large | ~$250 |
| ECR | Pay per storage | ~$10 |
| ALB | Pay per LCUs | ~$50 |
| CloudFront | Pay per request | ~$20 |
| **Total** | | **~$1,130/mo** |

---

*Generated as part of U Hr Production Transformation.*
