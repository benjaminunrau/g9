# Execution Plan

## Goal

Build a small, demonstrable real-estate CRM that satisfies the course requirements and is ready to run as an MVP. Work through the numbered steps in order; each step is a checklist and should be considered complete only when its exit check passes.

The plan ends when the MVP is built, tested, documented, and can be started reliably. Submission and defense preparation are included in the final step because the project must be explainable and reproducible, not just implemented.

## MVP boundary

**Included:** one seeded organization; ADMIN and AGENT roles; property and client CRUD; inquiries connecting clients and properties; login; a basic dashboard; PostgreSQL persistence; Spring Boot REST API; Angular SPA; validation, API documentation, and clean setup instructions.

**Not included:** public listing website, self-service organization signup, production multi-tenancy, subscriptions, messaging integrations, appointments, contracts, payments, property operations, maps, advanced analytics, and AI features.

The initial domain should have at least three related persisted entities and a one-to-many relationship. The planning model is Organization, User, Property, Client, and Inquiry. Keep the actual model as small as possible while supporting the approved workflow.

## Constraints to settle

- [ ] Confirm the topic was accepted by the professor if it has not already been submitted.
- [ ] Check Educa for the required Spring Boot, Angular, and PostgreSQL versions; update the scaffold if needed before feature work.
- [ ] Confirm team members and the applicable submission/defense session.
- [ ] Review the working domain, permission, and deletion defaults below with the team before treating them as final.
- [x] Choose session authentication as the course-compatible default; revisit only if course guidance requires a different approach.

Current scaffold versions: Spring Boot 4.1.2, Angular CLI 22.2.5 / Angular 22, PostgreSQL 18, Java 21 target, Maven Wrapper 3.10.0. Validate these against Educa rather than assuming they are the course-prescribed versions. Angular 22 also requires a supported Node version (22.22.3 or another version listed by Angular).

### Working domain defaults

These are initial implementation defaults based on the planning notes; the team should confirm them before the product rules are considered final.

| Entity | Initial data | Relationships |
|---|---|---|
| Organization | One seeded demo agency | Has users, properties, clients, and inquiries |
| User | Name, case-insensitive unique email, BCrypt hash, ADMIN/AGENT role, active flag | Belongs to one organization; may be assigned properties/inquiries |
| Property | Title, description, type, sale/rent, positive price, 3-letter currency code, city, status | Belongs to organization; optional assigned agent; may have inquiries |
| Client | Name, optional email/phone, internal notes | Belongs to organization; may have inquiries |
| Inquiry | Status, internal notes, timestamps | Links one client and one property; optional assigned agent |

- **Implemented permissions (simplified for the deadline):** ADMIN creates/deletes properties, assigns agents (`PUT /api/properties/{id}/agent`), deletes clients, and sees every inquiry. AGENT reads all properties and clients, creates/updates clients, edits only properties assigned to them, and creates/reads/updates status only on inquiries for their properties or assigned to them. ADMIN also manages agent accounts (`/api/users/agents`: list all, create, edit name/email, activate/deactivate, reset password; the Angular `/agents` screen). Only AGENT accounts are managed there: ADMIN accounts cannot be created, edited or deactivated through the API. Deactivated agents cannot sign in; their property assignments are kept.
- Clients are shared within the single organization. Agents can work with inquiries assigned to them or associated with their assigned properties; backend checks must enforce this when those endpoints are implemented.
- Organization and user records are not hard-deleted in the MVP. Property or client deletion is rejected while inquiries reference the record; database foreign keys use restrictive deletion.
- Persist enum values as language-neutral uppercase codes. Display labels are translated in Angular.
- Property create/update does not accept `organizationId` or `agentId` from the client; assignment is a separate authorized operation.

```mermaid
erDiagram
    ORGANIZATION ||--o{ USER : has
    ORGANIZATION ||--o{ PROPERTY : owns
    ORGANIZATION ||--o{ CLIENT : manages
    ORGANIZATION ||--o{ INQUIRY : receives
    USER o|--o{ PROPERTY : assigned
    USER o|--o{ INQUIRY : handles
    PROPERTY ||--o{ INQUIRY : attracts
    CLIENT ||--o{ INQUIRY : submits
```

## Numbered implementation checklist

### 1. Confirm constraints and make the starter runnable

- [x] Generate the Spring Boot and Angular applications.
- [x] Add local PostgreSQL Compose configuration and keep local credentials out of Git.
- [x] Add the API health endpoint, BCrypt `PasswordEncoder` bean, restricted-origin CORS baseline, and OpenAPI UI configuration.
- [x] Add a small Angular API-health check with visible loading, success, and failure states.
- [x] Verify backend tests, frontend tests/build, database startup, and live health/Swagger responses.
- [ ] Confirm the official dependency versions on Educa and change the scaffold if necessary.
- [ ] Have both team members run the starter locally.

**Exit check:** both applications build, PostgreSQL starts, `/api/health` returns `200`, Swagger UI opens, and both team members can run the starter.

### 2. Agree on the domain model and database rules

- [x] Draft the entities, relationships, fields, status values, ownership policy, and deletion behavior.
- [x] Implement the initial PostgreSQL schema and seed one demo organization.
- [x] Draft the ER diagram and working model defaults.
- [ ] Review and confirm the draft with both students.

**Exit check:** both students confirm and can explain the model, ownership, and deletion rules. The draft model/schema is in place; team review remains open.

### 3. Create the database schema and one property API vertical slice

- [x] Add an initial Flyway migration for the working schema.
- [x] Configure JPA entities and Property repository.
- [x] Add property request/response DTOs and Bean Validation.
- [x] Implement the property service and REST controller; keep business rules out of controllers.
- [x] Implement create, list, detail, update, and delete with appropriate HTTP statuses.
- [x] Add service/controller tests for seeded-organization handling, CRUD status codes, missing records, conflicts, and invalid input.
- [x] Verify Flyway/JPA schema compatibility against a running PostgreSQL instance.
- [ ] Add persistence-level tests for property read/write and delete restrictions.

**Exit check:** property CRUD works through the API against PostgreSQL, validation rejects bad requests, and tests verify success and failure cases. API/service behavior and schema compatibility are tested; a full persisted CRUD round-trip and foreign-key delete test remain.

### 4. Complete the required API and relational workflow

- [x] Implement full Client CRUD using the established layering and DTO conventions.
- [x] Add client request validation, normalization for optional contact fields, and tests for client CRUD routes.
- [x] Implement Inquiry creation linking existing Client and Property records.
- [x] Implement inquiry listing/detail and the minimum status-update workflow.
- [x] Reject invalid/missing relationship IDs and prevent cross-organization references.
- [x] Add uniform JSON error responses for validation, not-found, and data-conflict cases.
- [x] Standardize JSON responses for authentication/authorization failures when role-based authorization is implemented.
- [x] Verify CRUD HTTP verbs and the applicable `200`, `201`, `204`, `400`, `401`, and `404` responses.
- [x] Verify `403 Forbidden` responses after implementing role-based authorization (MockMvc tests).
- [x] Verify all migrations and entity/repository mappings against PostgreSQL.
- [x] Review the OpenAPI document for implemented routes and request DTOs.

**Exit check:** at least two entities have complete CRUD; the inquiry relationship works; the API meets R1–R5 and has meaningful tests and browsable documentation. Property and Client CRUD and the initial Inquiry workflow are implemented; end-to-end authenticated persistence checks and role-based `403` verification remain.

### 5. Implement authentication and backend authorization

- [x] Select and record session authentication.
- [x] Add persistent ADMIN and AGENT accounts and an opt-in, repeatable local demo-account seed using environment variables.
- [x] Hash and verify passwords through Spring Security's `PasswordEncoder` abstraction; use BCrypt for the course deliverable.
- [x] Ensure account/authentication code does not call BCrypt-specific APIs directly.
- [x] Require authentication for protected API routes.
- [x] Enforce ADMIN/AGENT permissions in the backend (`@PreAuthorize` on controllers).
- [x] Enforce agent ownership on every relevant lookup and mutation (`PropertyAccess`, `InquiryAccess`; agent filter on inquiry list); do not trust agent or organization IDs supplied by the client.
- [x] Keep CORS limited to the configured frontend origin; test permitted and rejected origins.
- [x] Test valid/invalid login, session persistence, logout, CSRF, and missing credentials (`401`).
- [x] Test insufficient-role access (`403`) after role authorization is implemented.

**Exit check:** both roles can authenticate; backend role and ownership authorization is tested independently of Angular; BCrypt is used through the replaceable encoder boundary; CORS is not wildcarded. Session authentication and login are in place; role/ownership enforcement and Angular integration remain.

### 6. Connect Angular authentication and the first protected feature

- [x] Add typed API access through Angular `HttpClient`.
- [x] Implement login, session/token handling, logout, and credential attachment for API requests.
- [x] Add route guards for authenticated and role-specific routes.
- [x] Connect the property list to the live API.
- [x] Show loading, empty, and recoverable error states.
- [x] Handle expired/invalid authentication without silently displaying success-shaped fallback data.
- [x] Add frontend tests for route guards and the API interceptor (credentials, CSRF header, 401 redirect). Component tests for forms/login still open.

**Exit check:** a user can log in and load a protected property list; direct API access still respects backend authorization.

### 7. Build the minimum complete CRM screens

- [x] Build property list, detail, create/edit form, and delete flow.
- [x] Build client list, detail, create/edit form, and delete flow.
- [x] Build an inquiry view with creation and status update using existing property/client records.
- [x] Build a basic dashboard with a small set of useful counts.
- [x] Ensure the SPA includes at least login, listing, create/edit form, and detail or dashboard screens.
- [x] Add client-side form validation that complements—not replaces—backend validation.
- [x] Make loading, empty, success, validation, and error states visible.
- [ ] Check keyboard access, visible focus, labels, contrast, and a narrow mobile viewport (labels/focus styles in place; manual pass pending).
- [x] Keep persisted enum/status values language-neutral; translate display labels in the UI.

**Exit check:** the UI supports the complete sign-in → property/client → inquiry workflow and meets R8–R10.

### 8. Verify the complete behavior against the test plan

- [ ] Complete the requirement-linked cases in [test-plan.md](test-plan.md).
- [ ] Run backend unit and integration tests, including database/migration, validation, authorization, and error cases.
- [ ] Run frontend unit/component tests, including guards, forms, loading/error states, and API interactions.
- [ ] Test ADMIN, AGENT, unauthenticated, and forbidden scenarios through the API and UI.
- [ ] Test invalid references, not-found IDs, and attempts to access another agent's records.
- [ ] Fix regressions caused by the implementation and rerun affected tests.
- [ ] Record the run date, commit, test commands, and results in the test plan.

**Exit check:** required behavior has passing evidence, and no known blocker remains in the core workflow or security checks.

### 9. Make setup and project records reproducible

- [ ] Complete the root README with exact prerequisites, versions, database startup, migration behavior, backend/frontend commands, and test commands.
- [ ] Document how local demo accounts are created and reset without publishing real credentials.
- [ ] Follow the README on a clean machine or clean environment and correct missing steps.
- [ ] Keep `AI.md` current with AI tools and original, unedited prompts as required by the assignment.
- [ ] Confirm both students have genuine, meaningful commits and can explain the full application.
- [ ] Verify no `.env`, passwords, tokens, private data, or unnecessary generated files are tracked.
- [ ] Add the professor as repository collaborator as required by the assignment.

**Exit check:** a clean environment can start the database, backend, and frontend using only the documented steps, and the repository meets R11–R12.

### 10. MVP readiness and course handoff

- [ ] Run the complete test suite and a final clean-start smoke test.
- [ ] Rehearse the full demo: login, both roles, property/client CRUD, inquiry workflow, and at least one error/authorization case.
- [ ] Practice one small live code change and have both students explain the relevant code.
- [ ] Confirm the final branch and repository contents; create the required final tag/commit for Educa.
- [ ] Submit the repository link, final tag/commit, team/topic details, and AI declaration by the applicable deadline.

**MVP ready when:** the required workflow runs reliably from a clean setup, R1–R12 have evidence, the final test-plan entries are current, and both students can demonstrate and explain the system.

## After the course: password algorithm migration

Argon2id is deliberately deferred until after the graded project unless the professor explicitly approves its use. When ready to adopt it:

- [ ] Select and review Argon2id parameters and runtime dependencies.
- [ ] Preserve the ability to verify existing BCrypt password hashes during migration.
- [ ] Define and test an explicit migration path, such as re-encoding a user's password after successful authentication.
- [ ] Roll out the new encoder only after migration behavior and recovery cases are verified.

## Working principles and risks

- Deliver small, reviewable vertical slices; connect the frontend early rather than building all backend features in isolation.
- Both students should work across features and review each other's security/domain decisions; avoid a permanent frontend/backend knowledge split.
- Keep multi-tenant production guarantees out of scope. An `organizationId` column alone does not provide tenant isolation.
- If Educa prescribes different versions, update them before feature implementation and rerun the starter checks.
- Reject scope additions that do not satisfy a course requirement or a validated MVP workflow.
