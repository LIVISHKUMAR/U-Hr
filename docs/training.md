# Training & Development Module

## Overview
Full training lifecycle: programs, LMS courses, employee nominations, completion tracking, scoring, and certification.

## Tables
- **courses** — LMS course library (title, description, category, duration, mandatory flag, skill tags, content URL).
- **training_programs** — scheduled training sessions (title, mode, category, dates, capacity, budget, status).
- **training_nominations** — employee enrollment + completion (program, employee, status, score, certificate URL).
- **course_skill_tags** — many-to-many skill tags for courses.

## Program Statuses
`PLANNED → IN_PROGRESS → COMPLETED` (or `CANCELLED`)

## Nomination Statuses
`NOMINATED → APPROVED → COMPLETED` (or `DROPPED`)

## REST Endpoints

### Stats
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/training/stats?companyId=` | Dashboard KPIs |
| GET | `/api/v1/training/nominations/summary?companyId=` | Per-program nomination summary |

### Programs
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/training/programs` | List all |
| GET | `/api/v1/training/programs/{id}` | Get by ID |
| POST | `/api/v1/training/programs` | Create |
| PUT | `/api/v1/training/programs/{id}` | Update |
| DELETE | `/api/v1/training/programs/{id}` | Delete |
| GET | `/api/v1/training/programs/company/{companyId}` | By company |

### Nominations
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/training/nominations` | List all |
| GET | `/api/v1/training/nominations/{id}` | Get by ID |
| POST | `/api/v1/training/nominations` | Nominate |
| PUT | `/api/v1/training/nominations/{id}/approve` | Approve |
| PUT | `/api/v1/training/nominations/{id}/complete` | Complete + score + cert |
| PUT | `/api/v1/training/nominations/{id}/drop` | Drop |
| GET | `/api/v1/training/nominations/program/{programId}` | By program |
| GET | `/api/v1/training/nominations/employee/{employeeId}` | By employee |

### Courses
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/training/courses` | List all |
| GET | `/api/v1/training/courses/{id}` | Get by ID |
| POST | `/api/v1/training/courses` | Create |
| PUT | `/api/v1/training/courses/{id}` | Update |
| DELETE | `/api/v1/training/courses/{id}` | Delete |
| GET | `/api/v1/training/courses/company/{companyId}` | By company |

## Feature Flags
| Flag | Default | Purpose |
|------|---------|---------|
| `feature.training` | `true` | Enables all training endpoints |
| `feature.training.programs` | `true` | Enables program management |
| `feature.training.courses` | `true` | Enables LMS course library |
| `feature.training.nominations` | `true` | Enables nomination workflow |

## Frontend Pages
- `/training` — 4 tabs: Stats (11 KPIs + nomination summary), Programs (CRUD table), Courses (card grid), Nominations (table + approve/complete/drop + nominate modal).
- Hooks: `useTraining.ts` — 16 hooks (stats, programs, courses, nominations).

## MVP Boundaries
- No actual content hosting (courses have a URL field only).
- No e-learning player or quiz engine.
- No automated certificate generation.
- No budget tracking integration.
- Skill tags are a simple element collection (no taxonomy).

## Rollback
Run `V2_10__training_enhancements_rollback.sql`.
Remove `/training` route + nav link.
