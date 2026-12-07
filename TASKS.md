# Task List

The build plan for the Claims Management API, in order.
Each phase is one branch and one pull request; branch names end in `-phase-N` (e.g. `feat/data-model-phase-2`). Tick a box (`[x]`) when the task is done and merged.
Requirement IDs (FR-1 … FR-7) refer to [README.md](README.md#project-requirements).

**Workflow for every phase:** plan → branch → build with tests → `mvn clean verify` (in Docker) → PR → human merge.

**Order:** a thin first version (register and retrieve claims) is containerized and deployed early (Phases 4–5), so every later feature ships to the live API as soon as it is merged.

---

## Phase 0 — Repo setup
Branch: `chore/ai-sdlc-setup`
- [x] AGENTS.md, CLAUDE.md, `.claude/settings.json` guardrails
- [x] README with project goals and requirements
- [x] Open and merge the setup PR into `main`

## Phase 1 — Project skeleton
Branch: `feat/project-skeleton-phase-1`
- [x] Create Spring Boot project: Java 25, Spring Boot 4.2, Maven. Dependencies: Web, Data JPA, Validation, PostgreSQL Driver, Flyway, Actuator
- [x] Create package layout: `controller`, `service`, `repository`, `entity`, `dto`, `exception`, `config`
- [x] `docker-compose.yml` with a PostgreSQL 17 `db` service and a `dev` service (Java 25 + Maven) so nothing needs installing
- [x] `application.yml` with `local` and `prod` profiles; all DB settings from environment variables; `ddl-auto=validate`
- [x] `.env.example` listing required variables (no real values)
- [x] Confirm app starts and `/actuator/health` returns `UP`

## Phase 2 — Data model
Branch: `feat/data-model-phase-2`
- [x] `V1__init.sql`: `claims`, `payments`, `claim_history` tables with keys, constraints, indexes
- [x] Enums: `ClaimStatus`, `HistoryEventType`, `PaymentMethod`
- [x] JPA entities: `Claim`, `Payment`, `ClaimHistory`
- [x] Repositories with the queries needed for filtering (status, adjuster, policy number)
- [x] `@DataJpaTest` repository tests

## Phase 3 — Register and retrieve claims (FR-1, FR-2)
Branch: `feat/claim-register-retrieve-phase-3`
- [x] Request/response DTOs with Bean Validation
- [x] Claim number generation
- [x] `ClaimService`: register (starts in `FNOL`), get by ID, list with filters + pagination
- [x] `POST /api/claims`, `GET /api/claims/{id}`, `GET /api/claims`
- [x] Global `@RestControllerAdvice`: consistent JSON errors for `400`, `404`, `409`
- [x] Service unit tests + `@WebMvcTest` controller tests

## Phase 4 — Docker
Branch: `feat/docker-phase-4`
- [x] Multi-stage `Dockerfile` (`maven:3.9-eclipse-temurin-25` build → `eclipse-temurin:25-jre-alpine` run, layered jar)
- [x] Low-memory JVM flags (e.g. `-XX:MaxRAMPercentage=75`), non-root user
- [x] `docker compose up --build` runs app + database together
- [x] `.dockerignore`

## Phase 5 — Cloud deployment
Branch: `feat/deploy-phase-5`
- [ ] Create Neon project (PostgreSQL 17) and database
- [ ] Create Render web service from the Dockerfile, auto-deploying from `main`
- [ ] Set environment variables in Render (never in the repo); `SPRING_PROFILES_ACTIVE=prod`
- [ ] Render health check path: `/actuator/health`
- [ ] Smoke-test the Phase 3 endpoints against the live URL

## Phase 6 — Update claims and assign adjusters (FR-3, FR-4)
Branch: `feat/claim-update-adjuster-phase-6`
- [ ] `PUT /api/claims/{id}`: edit only in `FNOL` / `INVESTIGATION`; refuse final statuses
- [ ] `PATCH /api/claims/{id}/adjuster`: assign/reassign; `FNOL` → `INVESTIGATION` on first assignment
- [ ] Record adjuster assignment in claim history
- [ ] Tests for allowed and refused cases
- [ ] Smoke-test on the live API after merge

## Phase 7 — Status transitions and history (FR-5, FR-7)
Branch: `feat/claim-status-history-phase-7`
- [ ] Single transition rule set in the service layer (allowed: `FNOL→INVESTIGATION`, `INVESTIGATION→APPROVED|REJECTED`, `APPROVED→SETTLED`)
- [ ] `PATCH /api/claims/{id}/status` with approved amount / rejection reason rules
- [ ] Every change writes `ClaimHistory` in the same transaction
- [ ] `GET /api/claims/{id}/history` (oldest first)
- [ ] Tests for every allowed **and** refused transition (`409`)
- [ ] Smoke-test on the live API after merge

## Phase 8 — Payments (FR-6)
Branch: `feat/payments-phase-8`
- [ ] `POST /api/claims/{id}/payments`: only for `APPROVED` claims
- [ ] Total payments cannot exceed the approved amount
- [ ] Settlement requires at least one payment
- [ ] Tests
- [ ] Smoke-test on the live API after merge

## Phase 9 — Documentation and polish
Branch: `docs/usage-phase-9`
- [ ] README "Getting started": prerequisites, run locally, run tests
- [ ] Example `curl` requests for each endpoint
- [ ] Live API URL in README
- [ ] Optional: OpenAPI/Swagger UI (springdoc), Testcontainers integration tests, GitHub Actions CI running `mvn clean verify` (in Docker)
