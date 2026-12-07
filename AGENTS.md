# AGENTS.md

Instructions for AI coding agents (Claude Code, Cursor, Copilot, Codex) working in this repo.
Keep this file short. Add a rule only when an agent makes the same mistake twice.

## Project
Standalone insurance claims management REST API: claim registration, retrieval, updates,
adjuster assignment, and claim status management across the claim lifecycle.

## Stack
- Java 25 (LTS), Spring Boot 4.x, Spring Data JPA (Hibernate 7), Maven 3.9 (run in Docker, see Commands)
- PostgreSQL 17: local via Docker Compose, production on Neon. Keep both on the same major version.
- Flyway for database migrations
- JUnit 6 + Mockito for tests
- Docker multi-stage build (Maven + Temurin 25 JDK → Temurin 25 JRE Alpine, non-root user), deployed on Render
- Let the Spring Boot BOM manage library versions; don't pin versions it already manages.

## Commands
Java and Maven run inside Docker (`dev` service in `docker-compose.yml`); nothing else needs installing.
- Start local DB: `docker compose up -d db`
- Run app:        `docker compose --profile dev up dev`  (from source, http://localhost:8080)
- Run image:      `docker compose up --build`  (production image + DB, 512 MB limit like Render)
- Test:           `docker compose run --rm dev mvn test`
- Full check:     `docker compose run --rm dev mvn clean verify`  (run before saying a task is done; needs the DB running)
- Health check:   `curl localhost:8080/actuator/health`

## Architecture
- Layered: `controller` → `service` → `repository`. Controllers never call repositories directly.
- Package by layer under `com.sravantipallela.claims`: `controller`, `service`, `repository`, `entity`, `dto`, `exception`, `config`.
- Controllers accept and return DTOs, never JPA entities.
- Business rules and validation live in the service layer; use Bean Validation (`@Valid`) on request DTOs.
- Errors go through one `@RestControllerAdvice` that returns consistent JSON error bodies with correct HTTP status codes.
- Core entities: `Claim`, `Payment`, `ClaimHistory`. Every status change writes a `ClaimHistory` row.
- Schema is owned by Flyway migrations in `src/main/resources/db/migration` (`V1__init.sql`, `V2__…`). Set `spring.jpa.hibernate.ddl-auto=validate`; Hibernate never creates or alters tables.

## Claim lifecycle
`FNOL → INVESTIGATION → APPROVED | REJECTED`, then `APPROVED → SETTLED`.
- `REJECTED` and `SETTLED` are final.
- All transitions go through one place in the service layer; invalid transitions return `409 Conflict`.
- Settlement requires an approved claim and a recorded payment.

## Configuration
- All environment-specific values (DB URL, user, password, port) come from environment variables, e.g. `SPRING_DATASOURCE_URL`. Never hard-code them.
- Use Spring profiles: `local` for Docker Compose, `prod` for Render + Neon.
- Keep the container memory-friendly (Render free tier): JVM flags like `-XX:MaxRAMPercentage=75` in the Dockerfile.

## Workflow
0. **Follow [TASKS.md](TASKS.md).** Work on the next unchecked phase only, and tick its boxes in the same PR that completes them.
1. **Plan first.** For anything beyond a one-line fix, propose a short plan and wait for approval before writing code.
2. **Branch.** Never commit to `main`. Use `feat/…`, `fix/…`, or `chore/…` branches. Branches for a TASKS.md phase end in `-phase-N`, e.g. `feat/data-model-phase-2`.
3. **Build with tests.** Unit tests for services (JUnit 5 + Mockito); `@WebMvcTest` for controllers; `@DataJpaTest` for repositories. Every new status rule gets a test for both the allowed and the rejected transition.
4. **Small commits.** One logical change per commit, with a clear imperative message ("Add adjuster assignment endpoint").
5. **Review, then PR.** Self-review the diff, then open a pull request. A human merges it.

## Definition of done
- `docker compose run --rm dev mvn clean verify` passes.
- New endpoints are covered by tests and listed in the README with an example request.
- No secrets, credentials, or real customer data in code, tests, or commits.

## Guardrails
- Never push to `main`, force-push, or rewrite pushed history.
- Never read, print, or commit `.env` files, Neon connection strings, or other secrets.
- Never add AI co-author or "Generated with" attribution lines to commits or PRs.
- Use fake/sample data only. Claims data may contain personal and health information.
- Ask before adding a Maven dependency, deleting files, or changing entities/database schema.
- Schema changes go in a new Flyway migration file. Never edit a migration that has already been committed.
- Never run destructive commands against the Neon (production) database.
- If requirements are unclear, ask instead of guessing.
