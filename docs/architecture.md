# U Hr HRIM System — Architecture Documentation

## 1. System Overview

**U Hr** is a world-class HRIM SaaS platform covering the employee lifecycle across **15 core modules** with **200+ features**.

### Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Frontend | React + TypeScript + Vite | 18.2 / 5.0 |
| State | Zustand + TanStack Query | 4.4 / 5.17 |
| API Gateway | Spring Cloud Gateway | 4.1 |
| Backend | Java 21 + Spring Boot | 3.2.2 |
| Security | Spring Security + JWT (jjwt) | 6.2 |
| Service Discovery | Netflix Eureka | 4.1 |
| Database | PostgreSQL 15 | Alpine |
| Cache | Redis 7 | Alpine |
| Events | Apache Kafka | 7.5 |
| Orchestration | Docker Compose / Kubernetes | — |

## 2. High-Level Architecture

```
Client Layer: React Web (:3000) → API Gateway (:8080) → 17 Microservices → PostgreSQL/Redis/Kafka
```

### Service Ports

| Service | Port | Service | Port |
|---------|------|---------|------|
| eureka-server | 8761 | payroll-service | 8085 |
| api-gateway | 8080 | recruitment-service | 8086 |
| auth-service | 8082 | performance-service | 8087 |
| employee-service | 8081 | training-service | 8088 |
| attendance-service | 8083 | benefits-service | 8089 |
| leave-service | 8084 | compliance-service | 8090 |
| separation-service | 8091 | analytics-service | 8092 |
| onboarding-service | 8093 | approval-service | 8094 |
| notification-service | 8095 | web (React) | 3040 |

### Startup Order
```
Zookeeper → Kafka → PostgreSQL → Redis → Eureka → API Gateway → Auth → All Business Services → Web
```

## 3. Data Flow

### Authentication
```
User Login → auth-service (validates BCrypt) → JWT (access + refresh tokens)
Subsequent Requests → API Gateway JWT filter → Routes via lb:// → Target service
```

### Employee Lifecycle
```
Recruitment → Onboarding → Employee Mgmt → Attendance/Leave/Payroll → Performance → Separation
```

## 4. Database Design

Shared PostgreSQL database `uhr_main` with 19+ tables using UUID primary keys.

| Table | Module | Purpose |
|-------|--------|---------|
| companies | Org | Multi-tenant company setup |
| departments | Org | Hierarchical department tree |
| positions | Org | Job titles, grades, levels |
| employees | Employee | 360° employee master record |
| users | Auth | Login credentials, RBAC roles |
| attendance_records | Attendance | Daily check-in/out |
| shifts | Attendance | Shift definitions |
| leave_types | Leave | Leave type configurations |
| leave_balances | Leave | Per-employee leave accruals |
| leave_applications | Leave | Leave requests with approval |
| salary_structures | Payroll | Pay configurations |
| salary_components | Payroll | Earnings & deductions |
| payroll_runs | Payroll | Monthly processing records |
| job_requisitions | Recruitment | Open positions |
| candidates | Recruitment | ATS candidate database |
| appraisal_cycles | Performance | Review periods |
| goals | Performance | KRA/KPI tracking |
| audit_logs | Compliance | System audit trail |
| revoked_tokens | Auth | JWT token revocation |

## 5. Security Architecture

- **JWT** authentication with configurable expiration (1hr access / 7-day refresh)
- **RBAC** with 7 roles: SUPER_ADMIN → HR_ADMIN → HR_MANAGER → HR_EXECUTIVE → MANAGER → TEAM_LEADER → EMPLOYEE
- **Rate Limiting** via Redis-backed `RequestRateLimiter` in API Gateway
- **BCrypt** password hashing with account lockout support
- **CORS** configuration per-service

## 6. Known Limitations

| Issue | Impact | Priority |
|-------|--------|----------|
| Single shared database | Service coupling | High |
| No MFA implementation | Admin security risk | Medium |
| No Prometheus/Grafana | No production observability | High |
| No CI/CD pipeline | Manual deployments | High |
| No field-level encryption | PII at rest unencrypted | High |
| Minimal test coverage | Regression risk | High |
| ~20% feature implementation | Core functionality gaps | Critical |

*Generated as part of U Hr Production Transformation.*
