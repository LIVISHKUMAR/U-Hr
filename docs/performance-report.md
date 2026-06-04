# U Hr — Performance Optimization Report

**Date:** 2026-06-04

---

## 1. Optimizations Applied

### Docker Compose Resource Limits
Every container now has defined CPU and memory limits to prevent resource exhaustion:

| Service | Memory Limit | CPU Limit | Reservations |
|---------|-------------|-----------|--------------|
| PostgreSQL | 512 MB | 1.0 | 256 MB / 0.25 |
| Redis | 192 MB | 0.5 | 64 MB / 0.1 |
| Kafka | 512 MB | 1.0 | — |
| Zookeeper | 256 MB | 0.5 | — |
| Eureka Server | 512 MB | 0.5 | — |
| API Gateway | 512 MB | 1.0 | 256 MB / 0.25 |
| Auth Service | 512 MB | 1.0 | 256 MB / 0.25 |
| Each Business Svc | 512 MB | 1.0 | — |
| Web (Node.js) | 1 GB | 2.0 | — |

**Estimated total Docker memory: ~8 GB** (down from unlimited)

### Redis Optimization
- Added `--maxmemory 128mb --maxmemory-policy allkeys-lru` to prevent unbounded memory growth
- LRU eviction ensures cache stays within bounds

### Kafka Optimization
- Configured `KAFKA_LOG_RETENTION_HOURS: 168` (7 days) to prevent disk bloat
- Configured `KAFKA_LOG_RETENTION_BYTES: 1073741824` (1 GB max)

### Service Startup Order
Services now use `condition: service_healthy` dependencies, ensuring:
- PostgreSQL is accepting connections before services start
- Eureka is ready before services register
- Auth service is healthy before API Gateway routes to it

This eliminates the 503 errors caused by premature routing.

---

## 2. JVM Tuning Recommendations

Current: `-Xms256m -Xmx512m` per service

### Production Recommendation
```
JAVA_OPTS=-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

| Setting | Value | Purpose |
|---------|-------|---------|
| UseContainerSupport | true | Respect Docker memory limits |
| MaxRAMPercentage | 75% | Use 75% of container limit |
| UseG1GC | — | Low-latency garbage collector |
| MaxGCPauseMillis | 200 | Target 200ms max GC pause |

### Per-Service Memory Allocation (Production)

| Tier | Services | Heap | Container |
|------|----------|------|-----------|
| Tier 1 (Critical) | API Gateway, Auth | 1 GB | 1.5 GB |
| Tier 2 (Core) | Employee, Attendance, Leave, Payroll | 768 MB | 1 GB |
| Tier 3 (Support) | All others | 512 MB | 768 MB |

---

## 3. Database Performance

### Recommended PostgreSQL Tuning
```ini
# postgresql.conf for production
shared_buffers = 256MB          # 25% of container RAM
effective_cache_size = 768MB    # 75% of container RAM
work_mem = 4MB
maintenance_work_mem = 128MB
max_connections = 200
random_page_cost = 1.1          # SSD-optimized
effective_io_concurrency = 200  # SSD-optimized
```

### Connection Pool (HikariCP)
All Spring Boot services should configure:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

---

## 4. Frontend Performance

### Current Stack (Already Optimized)
- **Vite** for fast HMR and optimized builds
- **React 18** with concurrent features
- **TanStack Query** for efficient server-state caching
- **Zustand** for minimal client-state overhead

### Recommendations
1. Enable Vite build compression (gzip/brotli)
2. Add React.lazy() code splitting for all page routes
3. Implement service worker for offline caching
4. Add image optimization pipeline (WebP conversion)

---

## 5. Scalability Recommendations

### Horizontal Scaling (Kubernetes)
| Service | Min Replicas | Max Replicas | CPU Target |
|---------|-------------|-------------|------------|
| API Gateway | 2 | 10 | 70% |
| Auth Service | 2 | 5 | 70% |
| Employee Service | 2 | 8 | 70% |
| Other Business Services | 1 | 5 | 70% |
| Web | 2 | 10 | 60% |

### Database Scaling
1. **Read Replicas** for analytics/reporting queries
2. **Connection pooling** via PgBouncer for >50 services
3. **Table partitioning** for `attendance_records`, `audit_logs` (time-based)

---

*Generated as part of U Hr Production Transformation.*
