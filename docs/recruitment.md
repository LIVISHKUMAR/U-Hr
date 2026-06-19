# Recruitment Module

## Overview
Full-cycle recruitment: requisitions, candidate tracking, interview scheduling, pipeline board, offer letters, and job postings.

## Tables
- **job_requisitions** — open positions (title, department, vacancies, grade, skills, dates, status).
- **candidates** — applicant records (name, email, source, expected salary, requisition link).
- **interviews** — scheduled rounds (candidate, requisition, round name, date, duration, feedback, decision).
- **job_postings** — public/external ads (requisition, title, description, location, employment type, status).
- **candidate_pipelines** — per-stage tracking (candidate, requisition, stage, entered/exited timestamps, duration, decision, feedback).
- **offer_letters** — formal offers (candidate, requisition, position, salary, currency, joining date, validity, status).

## Pipeline Stages
`APPLIED → SCREENING → SHORTLISTED → INTERVIEW → OFFER → HIRED`

At any stage, a candidate can be **rejected** (pipeline exit with `REJECT` decision).

## REST Endpoints

### Requisitions
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/recruitment/requisitions` | List all |
| GET | `/api/v1/recruitment/requisitions/{id}` | Get by ID |
| POST | `/api/v1/recruitment/requisitions` | Create |
| PUT | `/api/v1/recruitment/requisitions/{id}` | Update |
| DELETE | `/api/v1/recruitment/requisitions/{id}` | Delete |

### Candidates
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/recruitment/candidates` | List all |
| GET | `/api/v1/recruitment/candidates/{id}` | Get by ID |
| GET | `/api/v1/recruitment/candidates/by-requisition/{reqId}` | By requisition |
| POST | `/api/v1/recruitment/candidates` | Create |
| PUT | `/api/v1/recruitment/candidates/{id}` | Update |

### Interviews
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/recruitment/interviews` | List all |
| GET | `/api/v1/recruitment/interviews/{id}` | Get by ID |
| POST | `/api/v1/recruitment/interviews` | Schedule |
| PUT | `/api/v1/recruitment/interviews/{id}` | Update (status/feedback) |

### Pipeline
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/recruitment/pipeline/stats/{reqId}` | Stage counts |
| GET | `/api/v1/recruitment/pipeline/by-requisition/{reqId}` | Stage history |
| POST | `/api/v1/recruitment/pipeline/{candidateId}/enter/{reqId}/{stage}` | Enter stage |
| POST | `/api/v1/recruitment/pipeline/{candidateId}/reject/{reqId}/{stage}` | Reject at stage |

### Offer Letters
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/recruitment/offers` | List all |
| GET | `/api/v1/recruitment/offers/{id}` | Get by ID |
| POST | `/api/v1/recruitment/offers` | Create draft |
| POST | `/api/v1/recruitment/offers/{id}/send` | Mark sent |
| POST | `/api/v1/recruitment/offers/{id}/accept` | Candidate accepts |
| POST | `/api/v1/recruitment/offers/{id}/reject` | Candidate rejects |

### Job Postings
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/recruitment/postings` | List all |
| GET | `/api/v1/recruitment/postings/{id}` | Get by ID |
| POST | `/api/v1/recruitment/postings` | Create draft |
| POST | `/api/v1/recruitment/postings/{id}/publish` | Publish |

## Feature Flags
| Flag | Default | Purpose |
|------|---------|---------|
| `feature.recruitment` | `true` | Enables all recruitment endpoints |
| `feature.recruitment.pipeline` | `true` | Enables pipeline tracking + stats |
| `feature.recruitment.offers` | `true` | Enables offer letter workflow |

## Frontend Pages
- `/recruitment` — tabbed view: Requisitions, Candidates, Pipeline, Interviews, Offers, Postings.
- Hooks: `useRecruitment.ts` — `useRequisitions`, `useCandidates`, `useInterviews`, `usePostings`, `usePipelineByReq`, `usePipelineStats`, `useOffers`, `useEnterStage`, `useRejectStage`, `useSendOffer`, etc.

## MVP Boundaries
- No email sending (offer "send" just changes status).
- No background job/parsing.
- No integration with external job boards.
- Pipeline auto-advance on interview pass is a follow-up.
- Candidate source is a plain enum (no channel analytics).

## Rollback
Run `V2_6__recruitment_enhancements_rollback.sql`.
Remove `/recruitment` route and nav link.
