# Real Estate CRM

[Español](README.es.md) · English

Academic project for **Programación de Aplicaciones en Redes**, FP-UNA, 2026. A small, working internal CRM for a real-estate organization: Spring Boot REST API, Angular single-page application and PostgreSQL.

## Project scope

The academic version is an internal tool for one seeded organization:

- **Administrators** manage properties, clients, inquiries and agent accounts.
- **Agents** work with the properties assigned to them, plus clients and the inquiries on their properties.
- Data lives in PostgreSQL and is exposed through a Spring Boot REST API; an Angular SPA consumes it.

Main workflow: sign in, manage a property and a client, record an inquiry linking them, and update that inquiry's status.

**Out of scope for the academic MVP:** public listing portal, multi-organization onboarding or SaaS tenant management, billing, property-management operations, contract handling, WhatsApp automation and AI features.

## Features

- Session login with CSRF protection; two roles (ADMIN, AGENT) enforced in the backend with `@PreAuthorize` and ownership checks.
- Full CRUD for **properties** and **clients**; **inquiries** link a client to a property and move through the statuses New → Contacted → Visit scheduled → Closed.
- Dashboard with counts; the "Available" and "New inquiries" cards open the corresponding list already filtered. Property and inquiry lists have a status filter.
- **Agent management (ADMIN only):** list, create, edit, activate/deactivate and reset the password of agent accounts (`/agents` screen, `/api/users/agents` API). Deactivated agents cannot sign in; their property assignments are kept.
- Bean Validation with uniform JSON errors, OpenAPI/Swagger documentation, Flyway migrations, CORS restricted to the frontend origin, Angular route guards and an HTTP interceptor that sends credentials and the CSRF header.
- Loading, empty and error states on every screen; validated forms.

## Technology and versions

The versions below were checked against the ones published on Educa.

| Component | Version |
|---|---|
| Java | 21 (JDK, not only a JRE; JDK 21 is the validated setup) |
| Spring Boot | 4.1.2 |
| Angular / Angular CLI | 22.2 / 22.2.5 |
| Node.js | 22.22.3 or another version supported by Angular 22 |
| PostgreSQL | 18 (container image `postgres:18-alpine`) |
| Maven | 3.10.0 via the Maven Wrapper |

Passwords are hashed with **BCrypt** through Spring Security's `PasswordEncoder` abstraction, configured in one place (`SecurityConfiguration`) so the algorithm can be replaced after the course. Argon2id is deliberately deferred; see [docs/execution-plan.md](docs/execution-plan.md).

For the requirement mapping and work sequence see [docs/execution-plan.md](docs/execution-plan.md); for verification see [docs/test-plan.md](docs/test-plan.md). AI tools used and the unedited prompts are declared in [AI.md](AI.md).

## Local development

You need three terminals: database, backend and frontend.

### Prerequisites

- **JDK 21** (a full JDK with `javac`). If several JDKs are installed, select it explicitly, for example `export JAVA_HOME=/usr/lib/jvm/java-21-openjdk`. Maven fails with "release version 21 not supported" when it picks a JRE-only or older Java.
- Node.js 22.22.3 or another version supported by Angular 22, plus npm.
- Docker Compose or Podman Compose.
- Network access on first setup to download Maven and npm dependencies.

### 1. Configure and start the database

From the project root:

```sh
cp .env.example .env
docker compose up -d db        # or: podman compose up -d db
```

The database is bound to localhost only. The credentials in `.env.example` are for local development and must never be used in a deployed environment. On first start of the backend, Flyway creates the tables and the demo organization.

### 2. Demo accounts and sample data

Accounts and sample data are opt-in and driven by `.env` (which is git-ignored). To use the demo accounts, set:

```dotenv
DEMO_ADMIN_EMAIL=admin@demo.test
DEMO_ADMIN_PASSWORD=Admin12345!
DEMO_AGENT_EMAIL=agent@demo.test
DEMO_AGENT_PASSWORD=Agent12345!
DEMO_DATA_ENABLED=true
```

| Role | Email | Password | Can do |
|---|---|---|---|
| ADMIN | `admin@demo.test` | `Admin12345!` | Everything: create/delete properties, assign agents, delete clients, manage agent accounts, see all inquiries |
| AGENT | `agent@demo.test` | `Agent12345!` | Edit only properties assigned to them; manage clients; work with inquiries on their properties |

These are local development values only.

- **Accounts:** the email and password of a role must be set together. An account is created only if its email does not exist yet; existing passwords are never reset. Leave the values blank when no demo accounts are wanted.
- **Sample data:** with `DEMO_DATA_ENABLED=true` the first start loads 10 properties (all types, statuses and both currencies), 6 clients and 8 inquiries. It only runs when there are no properties or clients yet, and it assigns some properties to the demo agent: the agent sees 5 of the 8 inquiries, the admin sees all 8.
- **Start over:** run `docker compose down -v` (or `podman compose down -v`), then start the database and backend again.

### 3. Run the backend

```sh
cd backend
set -a
. ../.env
set +a
./mvnw spring-boot:run
```

- API: `http://localhost:8080` — health check at `/api/health`.
- Swagger UI: `http://localhost:8080/swagger-ui.html`. Health and API documentation are public; business APIs need a session.
- `GET /api/auth/csrf` sets the CSRF cookie required before `POST /api/auth/login`; then `GET /api/auth/me` and `POST /api/auth/logout` are available.

### 4. Run the frontend

```sh
cd frontend
npm ci
npm start
```

Open `http://localhost:4200` and sign in with a demo account. If the login page says "No se pudo conectar con el servidor", the backend is not running. The API base URL is set in [frontend/src/app/core/api-config.ts](frontend/src/app/core/api-config.ts).

### Tests

```sh
(cd backend && ./mvnw test)                       # needs JDK 21; no database required
(cd frontend && npm test -- --watch=false)
(cd frontend && npm run build)
```

Stop the database with `docker compose down`; add `-v` to also delete its data.

## Design principles

- Business rules live in services, not controllers.
- Authorization is enforced in the backend; Angular route guards are not a security boundary.
- Client-supplied agent or organization IDs never bypass ownership checks.
- Persisted status values are language-neutral; labels are translated in the UI.
- Referenced business records are not hard-deleted: property or client deletion is rejected while inquiries reference them.
- ADMIN accounts cannot be created, edited or deactivated through the API; only AGENT accounts are managed.
- Multi-tenant production guarantees are out of scope; an `organizationId` column alone is not tenant isolation.

## Repository layout

```text
backend/       Spring Boot API, Flyway migrations and backend tests
frontend/      Angular SPA and frontend tests
docs/          Execution plan and test plan
compose.yaml   Local PostgreSQL service
AI.md          AI tool declaration and unedited prompts
README.es.md   Spanish version of this file
```
