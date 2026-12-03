# Test Plan

## Purpose

Plan verification for the academic Real Estate CRM against assignment requirements R1–R12. Results from the 2026-12-02 runs are recorded in the traceability table and the run record below.

## Test environment

| Item | Value |
|---|---|
| OS / clean-machine target | Fedora Linux 43 (kernel 7.3.4); the clean run was a fresh clone on this same machine (no separate machine was available) |
| Java / JDK | JDK 21 for Maven (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk`); the machine default is a JDK-less Java 25 runtime |
| Spring Boot | 4.1.2 (confirmed against Educa) |
| Maven | 3.10.0 via Maven Wrapper |
| Angular / Angular CLI | Angular 22 / CLI 22.2.5 (confirmed against Educa) |
| Node.js | 22.22.3 |
| PostgreSQL | 18 container image `postgres:18-alpine` (confirmed against Educa); Podman 5.8.10 with Compose |
| Backend base URL | `http://localhost:8080` |
| Frontend origin | `http://localhost:4200`; this exact origin is configured for CORS |
| Database creation / migration command | `docker compose up -d db` (or `podman compose up -d db`); Flyway migrations run at backend startup |
| Seeded test users and roles | Local demo values from `.env`: ADMIN `admin@demo.test`, AGENT `agent@demo.test` (passwords in the README; development only) |
| Test data reset procedure | `docker compose down -v` (or `podman compose down -v`), then start the database and backend again |

## Test levels

1. **Backend unit tests:** service/domain behavior, validation and authorization decisions where practical.
2. **Backend integration tests:** REST endpoints, persistence, migrations, constraints, security, and error responses against a test database.
3. **Frontend unit/component tests:** form validation, loading/error/empty states, route guards, and component behavior.
4. **API contract/manual checks:** Swagger availability, request/response DTOs, HTTP methods and status codes.
5. **End-to-end/manual acceptance:** full role-specific user workflow through Angular and the live API.
6. **Clean-machine/reproducibility check:** follow README from a fresh environment and confirm the demo workflow.

Use the project's generated test tooling and existing test runner. Record exact commands in README after the applications are scaffolded.

## Requirement traceability checklist

Status values: `Not started`, `In progress`, `Pass`, `Fail`, `Blocked`. Record run date, build/commit, and evidence when a test is executed.

| ID | Requirement / scenario | Level | Expected result | Status | Evidence / notes |
|---|---|---|---|---|---|
| T-01 / R1 | Create and persist at least three related entities; verify one-to-many relationship | Integration | PostgreSQL stores valid related records and enforces references | Pass | Live PostgreSQL smoke 2026-12-02 (23/23 checks): property/client/inquiry rows persisted and read back through the API; FK restrict returns 409 on referenced delete; demo seed loads 10 properties, 6 clients, 8 inquiries (one-to-many property→inquiry, client→inquiry) |
| T-00 / scaffold | GET `/api/health` | Backend MVC test / manual | `200 OK` with `{"status":"UP"}`; no database required for the controller test | Pass | Maven test; live smoke check |
| T-00b / scaffold | GET a protected business API path without credentials | Backend MVC test / manual | `401 Unauthorized` | Pass | Maven test; live smoke check for `/api/properties` |
| T-00c / scaffold | Run Angular health component with API success/failure | Frontend unit test | Visible loading then success or actionable connection-error state | Pass | 3 Angular tests |
| T-00d / scaffold | Start PostgreSQL using Compose | Container / manual | PostgreSQL 18 accepts connections on the configured local port | Pass | `podman compose up -d db`; `pg_isready` |
| T-00e / schema | Start the application against PostgreSQL | Integration / manual | Flyway applies the initial schema and Hibernate validates entity mappings | Pass | Migration V1 and Hibernate validation succeeded; restarted current build and `/api/health` returned 200 |
| T-02 / R2 | Create a property | API / integration | `201 Created`; response contains stable ID and output DTO | Pass | MockMvc + Live PostgreSQL smoke 2026-12-02 (23/23 checks): POST → 201, stable UUID, persisted |
| T-03 / R2 | List properties | API / integration | `200 OK`; returns expected collection | Pass | MockMvc + Live PostgreSQL smoke 2026-12-02 (23/23 checks): list contains the created property |
| T-04 / R2 | Read property detail | API / integration | `200 OK` for existing ID; `404 Not Found` for unknown ID | Pass | MockMvc + Live PostgreSQL smoke 2026-12-02 (23/23 checks): 200 for existing ID, 404 uniform JSON for unknown ID |
| T-05 / R2 | Update property | API / integration | Correct update status and updated representation; invalid input rejected | Pass | MockMvc + Live PostgreSQL smoke 2026-12-02 (23/23 checks): PUT → 200 with updated title; invalid body → 400 |
| T-06 / R2 | Delete property | API / integration | `204 No Content` when deletion is allowed; referenced-record policy is enforced | Pass | MockMvc + Live PostgreSQL smoke 2026-12-02 (23/23 checks): unreferenced property DELETE → 204 then GET → 404; referenced → 409 |
| T-07 / R2 | Full CRUD for second entity (Client) | API / integration | Create/list/detail/update/delete and expected status codes work | Pass | MockMvc + Live PostgreSQL smoke 2026-12-02 (23/23 checks): client create 201, get 200, update 200, delete 204 (then 404), referenced delete 409 |
| T-08 / R2 | HTTP error statuses | API / integration | Relevant cases return `400`, `401`, `403`, and `404` as appropriate | Pass | Live PostgreSQL smoke 2026-12-02 (23/23 checks): 400 (validation), 401 (no cookie), 403 (agent), 404 (unknown ID) all return the uniform JSON error shape |
| T-09 / R3 | Layering and DTO boundaries | Review / unit | Controllers delegate; input/output DTOs are used; business rules live outside controllers | Pass | Review 2026-12-02: no controller references a repository or EntityManager; each feature has controller → service → repository plus request/response DTO records; role/ownership rules in services and `*Access` beans |
| T-10 / R4 | Invalid or missing request fields | API / integration | Bean Validation rejects input with uniform, useful JSON error shape | Pass | MockMvc field and class-level validation; Live PostgreSQL smoke 2026-12-02 (23/23 checks): invalid property (blank title, negative price, lowercase currency) → 400 with `fieldErrors` |
| T-11 / R4 | Invalid property/client references on inquiry | API / integration | Request is rejected; no orphan or partial inquiry is persisted | Pass | Service tests + Live PostgreSQL smoke 2026-12-02 (23/23 checks): unknown property or client ID on inquiry → 400/404; inquiry count unchanged afterwards (no partial row) |
| T-12 / R5 | Open Swagger UI / OpenAPI document | Manual / API | Documentation loads in browser and describes the implemented endpoints | Pass | Swagger/OpenAPI live check: 8 paths, 15 operations (count taken before the agent-management endpoints were added; not re-counted) |
| T-13 / R6 | Login with valid/invalid credentials | Integration / E2E | Valid credentials authenticate; invalid credentials receive a safe error | Pass | MockMvc tests and PostgreSQL smoke check verified valid login, generic invalid-login 401, session `/me`, logout, and CSRF cookie/header |
| T-14 / R6 | Password storage | Integration / review | Stored password is BCrypt-hashed and never returned by API | Pass | Opt-in demo seeder hashes with injected encoder; live database login verified; auth responses exclude password/hash fields |
| T-14a / maintainability | Password encoder boundary | Unit / review | Account/authentication code uses the injected `PasswordEncoder` contract and has no direct BCrypt-specific hashing calls | Pass | BCrypt configured only in the security configuration; seeder uses `PasswordEncoder` |
| T-14b / post-course migration | BCrypt-to-Argon2id migration design | Migration test / review | Existing BCrypt hashes remain verifiable during migration and are upgraded only through the documented, approved migration flow | Deferred | Run after the course, before enabling Argon2id |
| T-15 / R6 | Role-protected endpoints | Integration | ADMIN and AGENT permissions match the documented policy; forbidden access is `403` | Pass | MockMvc matrix + Live PostgreSQL smoke 2026-12-02 (23/23 checks): agent gets 403 on property create, client delete, unassigned property edit and inquiry status change; agent session gets 403 on `/api/users/agents/all`; admin succeeds |
| T-16 / R7 | CORS allowed frontend origin | Integration / manual | Configured frontend origin succeeds for intended requests | Pass | Backend MVC test for `http://localhost:4200` |
| T-17 / R7 | CORS disallowed origin | Integration / manual | Unconfigured origin is not granted access; wildcard `*` is not used | Pass | Backend MVC test returns `403` for an unconfigured origin |
| T-18 / R8 | Unauthenticated Angular navigation/API request | E2E | Protected route redirects/denies access; API request has no unauthorized success | Pass | Guard unit tests + interceptor 401 redirect pass; verified in headless Chromium walkthrough (ADMIN + AGENT) 2026-12-02 |
| T-19 / R8 | Role-aware route access and credentials | E2E | Guards reflect session/role and API credentials are attached on required requests | Pass | Role guard tests pass; interceptor sends credentials + CSRF header; verified in headless Chromium walkthrough (ADMIN + AGENT) 2026-12-02 |
| T-20 / R9 | Required SPA screens | E2E / manual | Login, listing, create/edit form, and detail or dashboard are reachable | Pass | Login, dashboard, property list/detail/form, client list/form, inquiry list/form built; verified in headless Chromium walkthrough (ADMIN + AGENT) 2026-12-02 |
| T-21 / R10 | HttpClient data flow | Component / E2E | UI displays API data and handles successful responses | Pass | Typed API services use HttpClient; live API verified with curl (CORS/CSRF); verified in headless Chromium walkthrough (ADMIN + AGENT) 2026-12-02 |
| T-22 / R10 | Loading, error, and empty states | Component / E2E | Each state is visible and recoverable; no silent failure | Pass | `app-state` shows loading and retryable error on lists/details; verified in headless Chromium walkthrough (ADMIN + AGENT) 2026-12-02 |
| T-23 / R10 | Form validation | Component / E2E | Invalid form cannot submit; field-level feedback is understandable | Pass | Reactive forms with validators and server field errors mapped to controls; verified in headless Chromium walkthrough (ADMIN + AGENT) 2026-12-02 |
| T-24 / workflow | Inquiry workflow | E2E / manual | User links a client to a property and updates inquiry status | Pass | Live PostgreSQL smoke 2026-12-02 (23/23 checks): client linked to property → inquiry 201 `NEW` → PATCH status `CONTACTED` → 200; UI screens for the same flow covered by the 2026-12-02 Chromium walkthrough (T-18 to T-23) |
| T-25 / R11 | Repository and documentation | Manual / review | Both students have meaningful commits; README explains clean setup; AI.md is present | Blocked | README (EN + ES) and AI.md are present and current. Commit history is from one author only; the second member could not commit because of computer problems. Requirement R11 (commits from both) is not met |
| T-26 / R12 | Clean-machine startup | Acceptance | Database, backend, and frontend run from documented instructions | Pass | Fresh clone on the development machine (Fedora 43), Podman Compose project name `g9clean` because an older copy was already running; started database, backend and frontend following only the README, no other fixes needed. Not tested on a second, different machine |
| T-27 / extra | Agent management (ADMIN only) | API / integration | ADMIN creates, edits, deactivates and resets the password of AGENT accounts; ADMIN accounts untouchable; AGENT gets `403` | Pass | 6 MockMvc + 5 service tests; live: create 201 (BCrypt hash, `createdAt` set), duplicate email 409 on `email`, short password 400, new agent can log in, deactivated agent login 401, reset password: new works / old 401, agent session 403 |
| T-28 / extra | Opt-in demo data seeder | Integration / manual | `DEMO_DATA_ENABLED=true` loads 10 properties, 6 clients, 8 inquiries once; ADMIN sees 8 inquiries, AGENT 5 | Pass | Verified live 2026-12-02 against PostgreSQL; no effect when the flag is off or data already exists |
| T-29 / extra | Status filters and dashboard links | Manual | Inquiry and property lists filter by status; dashboard cards "Consultas nuevas" and "Disponibles" open the filtered list | Pass | Implemented; Angular build and 8 tests pass; checked by clicking through the UI as ADMIN and AGENT on 2026-12-02 (manual, tester's report) |

## Core acceptance workflows

Items ticked below were verified through the live API on 2026-12-02 (script of 23 checks). The UI screens for the same flows were covered by the earlier headless Chromium walkthrough; the UI was also clicked through manually as both roles on 2026-12-02.

### ADMIN workflow

- [x] Sign in with seeded ADMIN account. (API, 2026-12-02)
- [x] Create, list, view, update, and delete a property where deletion policy permits. (API, 2026-12-02)
- [x] Create, list, view, update, and delete a client where deletion policy permits. (API, 2026-12-02)
- [x] Create an inquiry linking an existing client and property; update its status. (API, 2026-12-02)
- [x] Verify invalid input and missing records produce visible, useful errors. (API, 2026-12-02)
- [x] Verify ADMIN-only user or administrative functions, if included, are inaccessible to AGENT. (API, 2026-12-02)

### AGENT workflow

- [x] Sign in with seeded AGENT account. (API, 2026-12-02)
- [x] View and manage only properties permitted by the ownership policy. (API, 2026-12-02)
- [x] Attempt to access or change another agent's property; confirm backend rejects it. (API: edit of an unassigned property → 403; same ownership check applies to another agent's property)
- [x] Work with an inquiry and permitted client information according to the agreed policy. (API: agent lists 5 of 8 inquiries; status change on a foreign inquiry → 403)
- [ ] Verify changing client-supplied agent/organization identifiers cannot bypass ownership checks.

### Unauthenticated / negative workflow

- [x] Request a protected API route without credentials; confirm `401 Unauthorized`. (API, 2026-12-02)
- [x] Request a role-restricted route as the wrong role; confirm `403 Forbidden`. (API, 2026-12-02)
- [x] Submit malformed and semantically invalid payloads; confirm uniform `400 Bad Request` errors. (API, 2026-12-02)
- [x] Request unknown IDs and invalid references; confirm `404` or the explicitly chosen validation status. (API, 2026-12-02)
- [x] Attempt a disallowed cross-origin browser request; confirm CORS does not allow it. (API, 2026-12-02)

## Defect and run record

For each execution, record:

| Date | Commit / tag | Tester | Command or workflow | Passed / failed | Defect link / notes |
|---|---|---|---|---|---|
| 2026-10-30 | Working tree | Project scaffold | `./mvnw test`; `npm test -- --watch=false`; `npm run build`; Podman Compose database and live API smoke check | Passed | 3 backend tests, 3 frontend tests; build passed; health 200, Swagger 200, protected route 401 |
| 2026-10-31 | Working tree | Property API slice | `./mvnw test`; start app against local PostgreSQL; verify Flyway and JPA startup | Passed | 16 backend tests; Flyway V1 and Hibernate schema validation passed. Property controller/service tests use mocks; persisted CRUD round-trip is still open. |
| 2026-10-31 | Working tree | Client and inquiry APIs | `./mvnw test`; start full application against PostgreSQL | Passed | 35 backend tests, 0 failures/errors; five JPA entities and four repositories initialized; Flyway V1 and Hibernate validation passed; live health 200, OpenAPI 8 paths/15 operations, protected resource route 401 |
| 2026-10-31 | Working tree | Session authentication | `./mvnw test`; start app with temporary demo credentials; exercise CSRF/login/me/logout | Passed | 41 backend tests, 0 failures/errors; PostgreSQL-backed login and session verified; invalid login returned generic JSON 401; logout invalidated session; allowed-origin CSRF preflight passed |
| 2026-12-01 | Working tree | Role authorization | `JAVA_HOME=/usr/lib/jvm/java-21 ./mvnw test` | Passed | 50 backend tests, 0 failures/errors; method security + ownership beans |
| 2026-12-02 | Working tree | Frontend + live API smoke | `npm run build`; `npm test -- --watch=false`; curl flow with demo ADMIN/AGENT against PostgreSQL | Passed | 8 Angular tests; 53 backend tests. Live: agent 403 on create/delete, 403 on unassigned edit, assign agent 200, inquiry create/list/status 200, 409 on referenced delete, 400 validation JSON, 401 no cookie, 403 foreign origin. Found+fixed agent inquiry list returning empty (inner join) |
| 2026-12-02 | `9e58ac2` (code identical to `dbf7161`) | benjaminunrau, with Claude Code | `JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./mvnw test`; `npm test -- --watch=false`; `npm run build` | Passed | 64 backend tests (0 failures/errors), 8 Angular tests, production build OK |
| 2026-12-02 | `9e58ac2` | benjaminunrau, with Claude Code | Scripted live API smoke (23 checks) against PostgreSQL: property/client/inquiry CRUD and workflow, referential 409, validation 400, 404, role 403, no-cookie 401, CORS allowed/disallowed origin; plus unreferenced deletes → 204 → 404; agent management flow | Passed | 23/23 passed. Left a few `Smoke` rows in the local database (referenced rows cannot be deleted); reset with `down -v` |
| 2026-12-02 | fresh clone of `main` (exact commit not recorded) | benjaminunrau | README-only startup on the development machine (Fedora 43), compose project name `g9clean` | Passed | Database, backend and frontend started and worked as documented; no fixes needed. Second member could not test (computer problems); same system as development |

For each failure, capture the smallest reproducible input, expected result, actual result, and whether it blocks the assignment rubric or demo. Re-run the affected case and relevant regression checks after a fix.

## Release readiness

- [ ] All required R1–R12 cases have passing evidence.
- [ ] No known blocker remains in login, role enforcement, CRUD, inquiry workflow, or clean startup.
- [x] Test commands and setup steps in README match the final repository (clean run 2026-12-02).
- [x] Full demo rehearsed with both role accounts and at least one intentional error case (UI click-through 2026-12-02).
- [ ] Both students can run the tests and explain representative backend, frontend, and security behavior.
