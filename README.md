# Insurance Claims Management REST API

A standalone REST API that models how an insurance claim moves from first report to final settlement.

> **Status:** in development. Requirements below describe the target scope; progress is tracked in [TASKS.md](TASKS.md).

## What is this?

This project has two goals:

1. **Demonstrate the insurance claims flow.** It models the real-world journey of a claim: a policyholder reports a loss (FNOL), an adjuster investigates, the claim is approved or rejected, and approved claims are settled with a payment. Every step is tracked and auditable.
2. **Demonstrate hands-on technical skills.** It is built the way a production backend service would be: Java and Spring Boot with a layered architecture, a relational PostgreSQL schema, business-rule validation, automated tests, Docker containerization, and cloud deployment on Render with a managed Neon database. It is developed with an AI-driven SDLC (Claude Code) under explicit guardrails, with plan-first changes and human-reviewed pull requests.

## Claim lifecycle

```
FNOL ──► INVESTIGATION ──► APPROVED ──► SETTLED
                     └──► REJECTED
```

| Status | Meaning |
|---|---|
| `FNOL` | First Notice of Loss: the claim has been reported. |
| `INVESTIGATION` | An adjuster is assigned and reviewing the claim. |
| `APPROVED` | The claim is valid and an amount has been approved. |
| `REJECTED` | The claim is denied. Final. |
| `SETTLED` | Payment has been made. Final. |

## Tech stack

| Area | Technology |
|---|---|
| Language / framework | Java 25 (LTS), Spring Boot 4 |
| Persistence | Spring Data JPA (Hibernate 7), PostgreSQL 17 |
| Database migrations | Flyway |
| Testing | JUnit 6, Mockito |
| Build | Maven 3.9 (runs in Docker; no local Java needed) |
| Containers | Docker multi-stage build (Temurin 25 JRE Alpine runtime, non-root, low-memory JVM), Docker Compose for local dev |
| Hosting | Render (API), Neon (managed PostgreSQL) |
| Process | AI-driven SDLC with Claude Code (see [AGENTS.md](AGENTS.md)) |

---

## Project requirements

### Functional requirements

**FR-1 Claim registration (FNOL)**
- Register a new claim with policy number, claimant name, contact details, incident date, incident description, and claimed amount.
- A new claim starts in `FNOL` status and gets a unique claim number.
- Reject invalid input: missing required fields, an incident date in the future, or a claimed amount of zero or less.

**FR-2 Claim retrieval**
- Get a single claim by ID, including its current status, assigned adjuster, payments and history.
- List claims with filters (status, adjuster, policy number) and pagination.

**FR-3 Claim updates**
- Update claim details (description, contact details, claimed amount) while the claim is in `FNOL` or `INVESTIGATION`.
- Claims in a final status (`REJECTED`, `SETTLED`) cannot be edited.

**FR-4 Adjuster assignment**
- Assign or reassign an adjuster to a claim.
- Assigning an adjuster to an `FNOL` claim moves it to `INVESTIGATION`.

**FR-5 Claim status management**
- Change status only through allowed transitions:
  - `FNOL → INVESTIGATION`
  - `INVESTIGATION → APPROVED` (requires an approved amount, not more than the claimed amount)
  - `INVESTIGATION → REJECTED` (requires a rejection reason)
  - `APPROVED → SETTLED` (requires a recorded payment)
- Any other transition is refused with `409 Conflict` and a clear error message.

**FR-6 Payments**
- Record a payment against an approved claim (amount, date, method, reference).
- Total payments cannot exceed the approved amount.

**FR-7 Claim history (audit trail)**
- Every status change and adjuster assignment is recorded with old value, new value, timestamp, and reason/notes.
- History can be retrieved for any claim, oldest first.

### Planned endpoints

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/claims` | Register a claim (FNOL) |
| `GET` | `/api/claims/{id}` | Get one claim |
| `GET` | `/api/claims` | List/filter claims |
| `PUT` | `/api/claims/{id}` | Update claim details |
| `PATCH` | `/api/claims/{id}/adjuster` | Assign adjuster |
| `PATCH` | `/api/claims/{id}/status` | Change status |
| `POST` | `/api/claims/{id}/payments` | Record a payment |
| `GET` | `/api/claims/{id}/history` | Get claim history |

### Data model

- **Claim**: claim number, policy number, claimant details, incident date and description, claimed amount, approved amount, status, assigned adjuster, timestamps.
- **Payment**: belongs to a claim; amount, payment date, method, reference.
- **ClaimHistory**: belongs to a claim; event type, old value, new value, notes, timestamp.

### Non-functional requirements

- **Architecture:** layered Controller → Service → Repository; DTOs at the API boundary; business rules in the service layer.
- **Errors:** consistent JSON error responses in RFC 9457 Problem Details format (`title`, `status`, `detail`, plus `errors` per field for validation) with correct HTTP status codes (`400` validation, `404` not found, `409` invalid transition).
- **Data consistency:** status changes and their history records are saved in one transaction.
- **Schema management:** the database schema is created and changed only through versioned Flyway migrations, so local and Neon databases always match.
- **Configuration:** all environment-specific settings (database URL, credentials, port) come from environment variables; `local` and `prod` Spring profiles.
- **Observability:** health endpoint at `/actuator/health` used by Render health checks.
- **Containerization:** multi-stage Docker build; JVM tuned for low memory to fit Render's free tier.
- **Testing:** unit tests for service rules (including every allowed and refused transition), controller tests, and repository tests.
- **Security of data:** sample/fake data only; no secrets committed to the repository.

### Out of scope (for now)

- Authentication and user roles
- Policy management (policies are referenced by number only)
- Document/file uploads
- Frontend UI

---

## Getting started

Setup and run instructions will be added once the first version of the API is in place.
