# Performance Management Module

## Overview
Full performance lifecycle: appraisal cycles, goals/OKRs, self+manager+HR appraisals, 360° feedback, competency assessment, and performance analytics.

## Tables
- **appraisal_cycles** — review cycles (name, dates, type, status).
- **goals** — employee goals (title, description, category, weight, target, score, status).
- **appraisals** — multi-rater reviews (self/manager/HR ratings + comments + final rating).
- **performance_feedback** — 360° feedback (reviewer, relationship, strengths, improvements, rating).
- **competencies** — competency definitions (name, category, active flag).
- **competency_assessments** — employee competency ratings (self/manager ratings per competency).

## REST Endpoints

### Stats
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/performance/stats` | Dashboard KPIs |

### Cycles
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/performance/cycles` | List all |
| GET | `/api/v1/performance/cycles/{id}` | Get by ID |
| POST | `/api/v1/performance/cycles` | Create |
| PUT | `/api/v1/performance/cycles/{id}` | Update |
| DELETE | `/api/v1/performance/cycles/{id}` | Delete |

### Goals
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/performance/goals` | List all |
| GET | `/api/v1/performance/goals/employee/{employeeId}` | By employee |
| GET | `/api/v1/performance/goals/cycle/{cycleId}` | By cycle |
| POST | `/api/v1/performance/goals` | Create |
| PUT | `/api/v1/performance/goals/{id}` | Update |
| DELETE | `/api/v1/performance/goals/{id}` | Delete |

### Appraisals
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/performance/appraisals` | List all |
| GET | `/api/v1/performance/appraisals/employee/{employeeId}` | By employee |
| GET | `/api/v1/performance/appraisals/cycle/{cycleId}` | By cycle |
| POST | `/api/v1/performance/appraisals` | Create |
| PUT | `/api/v1/performance/appraisals/{id}` | Update |
| DELETE | `/api/v1/performance/appraisals/{id}` | Delete |
| POST | `/api/v1/performance/appraisals/{id}/calculate` | Calculate final |

### Feedback
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/performance/feedback/employee/{employeeId}` | By employee |
| GET | `/api/v1/performance/feedback/appraisal/{appraisalId}` | By appraisal |
| GET | `/api/v1/performance/feedback/cycle/{cycleId}` | By cycle |
| GET | `/api/v1/performance/feedback/summary?employeeId=&cycleId=` | Summary |
| POST | `/api/v1/performance/feedback` | Submit feedback |
| DELETE | `/api/v1/performance/feedback/{id}` | Delete |

### Competencies
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/performance/competencies?companyId=` | List |
| POST | `/api/v1/performance/competencies` | Create |
| PUT | `/api/v1/performance/competencies/{id}` | Update |
| DELETE | `/api/v1/performance/competencies/{id}` | Delete |
| POST | `/api/v1/performance/assessments` | Create assessment |
| PUT | `/api/v1/performance/assessments/{id}` | Update assessment |

## Frontend Pages
- `/performance` — 6 tabs: Stats (10 KPIs), Cycles, Goals, Appraisals, Feedback (with summary), Competencies.
- Hooks: `usePerformance.ts` — 22 hooks.

## MVP Boundaries
- Final rating is integer average of self/manager/HR.
- No email notifications.
- No calibration/ranking views.
- Competency assessment is manual (no auto-linking to appraisals).
- No performance improvement plan (PIP) tracking.

## Rollback
Run `V2_9__performance_enhancements_rollback.sql`.
Remove `/performance` route + nav link.
