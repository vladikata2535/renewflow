# RenewFlow

[![CI](https://github.com/vladikata2535/renewflow/actions/workflows/ci.yml/badge.svg)](https://github.com/vladikata2535/renewflow/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-blue)
![React 18](https://img.shields.io/badge/React-18-blue)

RenewFlow is a contract renewal platform for store agents of NovaTel, a fictional mobile operator.
An agent looks up a customer, sees immediately whether the customer can renew and why not if they
cannot, picks one of the offers that apply to the customer's segment, prints a generated PDF
contract and confirms the signature. The previous contract is replaced and a new one starts the
day after it ends. Every step is recorded in an audit trail, and administrators manage the offer
catalogue and follow renewals on a dashboard. The point is that every agent in every store renews
contracts the same way, with the same rules, and that every decision can be traced afterwards.
All people, plans and prices in the demo data are invented.

## Screenshots

| Sign in | Customer and eligibility |
|---|---|
| ![Login](docs/screenshots/login.png) | ![Customer details with eligibility](docs/screenshots/customer-eligibility.png) |
| **Renewal wizard with contract preview** | **Dashboard** |
| ![Renewal wizard](docs/screenshots/renewal-wizard.png) | ![Dashboard](docs/screenshots/dashboard.png) |

## Architecture

```mermaid
flowchart LR
    browser[Browser<br/>React SPA] -->|HTTPS| nginx[nginx :3000<br/>static files + /api proxy]
    nginx -->|/api/v1| api[Spring Boot API :8080]
    api -->|JPA, Flyway| db[(PostgreSQL 16)]
    api -->|generated PDFs| files[(Document storage<br/>volume)]
```

The frontend is built into static files and served by nginx, which also proxies `/api` to the
backend, so the browser only ever talks to one origin. The backend is a single Spring Boot
application organised by feature: `auth`, `customer`, `contract`, `offer`, `eligibility`,
`renewal`, `document`, `audit`, `dashboard` and `common`.

## Renewal lifecycle

```mermaid
stateDiagram-v2
    [*] --> DRAFT: agent selects an eligible offer
    DRAFT --> PENDING_SIGNATURE: contract PDF generated
    PENDING_SIGNATURE --> PENDING_SIGNATURE: contract regenerated
    PENDING_SIGNATURE --> SIGNED: customer signed
    DRAFT --> CANCELLED: reason given
    PENDING_SIGNATURE --> CANCELLED: reason given
    SIGNED --> [*]
    CANCELLED --> [*]
```

Signing marks the previous contract `REPLACED` and creates a new `ACTIVE` contract with the
offer's duration and discounted price. Any other transition is rejected with `409 Conflict`.

## Quick start

Requirements: Docker with Compose.

```bash
docker compose up --build
```

| What | Where |
|---|---|
| Application | http://localhost:3000 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health | http://localhost:8080/actuator/health |

| Role | Username | Password |
|---|---|---|
| Store agent | `agent` | `agent123` |
| Administrator | `admin` | `admin123` |

Customers worth opening: `NT-100236` (eligible, with an older contract and a cancelled renewal),
`NT-100376` (unpaid balance), `NT-100404` (renewal already in progress), `NT-100313` (contract
expired too long ago) and `NT-100348` (contract not yet in the renewal window). The search accepts
names, customer numbers and phone numbers in either `0888…` or `+359888…` form.

### Running without Docker

Start PostgreSQL 16 with a `renewflow` database owned by `renewflow`/`renewflow`, then:

```bash
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```

The Vite dev server runs on http://localhost:5173 and proxies `/api` to the backend.

## Features

- Customer search by name, customer number or phone number, with paging.
- Customer page with contracts, renewal history and an eligibility panel that either offers the
  matching offers or lists every reason the customer cannot renew.
- Renewal wizard: choose offer, review, generate the contract with an inline PDF preview and
  download, confirm the signature. Cancelling asks for a reason.
- Renewal list with status filter and a details page that offers only the actions the current
  state allows.
- Administration: offer catalogue with create, edit and activate or deactivate; filterable audit
  log; dashboard with renewals per day and per offer and the signed-to-cancelled conversion rate.
- JWT sign-in with silent token refresh, role-based navigation and API access.

## Design decisions

**Packages by feature, not by layer.** Each business area keeps its entity, repository, service,
controller, DTOs and MapStruct mapper together. A change to renewals stays inside `renewal`, and
the public surface of a feature is the handful of types other features actually need.

**Eligibility as composable rules.** `RenewalWindowRule`, `UnpaidBalanceRule` and
`OpenRenewalRule` each check one thing against a small immutable context and return an optional
reason. `EligibilityEvaluator` runs all of them and collects every reason instead of stopping at
the first, so an agent sees the whole picture at once. Adding a rule is a new class, and each rule
has its own unit test. The 60 and 90 day windows come from configuration.

**State transitions in the service layer.** The allowed transitions live in one table in
`RenewalTransitions`; the service checks it before calling the entity's state-changing methods, and
an invalid move returns `409` with the current and target status. The API also returns the actions
allowed for each renewal, so the frontend never duplicates the state machine. A partial unique index
guarantees at most one open renewal per customer even under concurrent requests, and an optimistic
lock version protects against two agents acting on the same renewal.

**Audit through application events.** Services publish `RenewalEvent`, `OfferChangedEvent` and
`UserLoggedInEvent` and never call audit code. One listener turns them into `audit_event` rows with
JSON details. It runs before commit in the same transaction, so a transition and its audit entry
are stored together or not at all.

**Injectable clock.** Every date decision (eligibility windows, contract start and end, contract
numbers, token expiry) goes through a `java.time.Clock` bean, so tests pin "today" and the seed
data uses dates relative to the migration date.

**JWT with refresh tokens.** Login returns a 15 minute access token and a 7 day refresh token,
both signed HMAC-SHA256 JWTs validated by Spring Security's resource server support. A
`token_type` claim stops a refresh token being used as an access token and the other way round.
401 and 403 responses use the same problem format as the rest of the API. In the browser the access
token is kept in memory and the refresh token in local storage; the axios interceptor refreshes
once per burst of failed requests and signs the user out if the refresh is rejected.

**TanStack Query for server state.** All server data goes through query hooks with explicit keys.
Mutations update the renewal they changed and invalidate the customer, eligibility, renewal list
and dashboard queries that depend on it, so screens stay consistent without manual reloads.

**Contracts as documents.** OpenPDF renders an A4 contract with a number in the form
`RF-YYYYMMDD-XXXXX` taken from a database sequence. The file is written to a configurable directory
with an atomic move, and the path is stored on the renewal. Regenerating keeps the contract number.

**Errors as RFC 7807 problems.** One `@RestControllerAdvice` maps every failure to
`application/problem+json` with a stable `errorCode` (`VALIDATION_FAILED`, `NOT_ELIGIBLE`,
`INVALID_STATE_TRANSITION`, `ACCESS_DENIED` and others) and, where useful, the field violations or
eligibility reasons.

## Testing

```bash
cd backend && ./mvnw verify
cd frontend && npm run lint && npm run typecheck && npm test && npm run build
```

- **Backend unit tests**: every eligibility rule and the evaluator with a fixed clock, all allowed
  and forbidden renewal transitions, contract term calculation, contract number generation, PDF
  content (read back with the PDF parser), document storage, JWT issuing and validation, audit event
  mapping, dashboard calculations and phone number search normalisation.
- **Backend integration tests** (`*IT`, Failsafe, `@SpringBootTest` with Testcontainers PostgreSQL and
  MockMvc): the full create, generate, download and sign flow including the replaced contract and the
  audit trail; `NOT_ELIGIBLE` for unpaid balance and open renewals; offers outside the segment; `409`
  for invalid transitions; `401` without or with a bad token; `403` for agents on every admin
  endpoint; token refresh; search, paging and eligibility; offer administration and the dashboard.
  The schema is rebuilt from the migrations before each test. These tests need Docker.
- **Frontend tests** (Vitest and React Testing Library, API layer mocked): login validation and error
  states, the eligibility panel in both states, wizard step navigation and protected route redirects.
- **CI** runs the backend build, the frontend checks and then starts the stack with Docker Compose and
  completes a renewal through nginx.

## Roadmap

- Real e-signature provider instead of the in-store confirmation.
- Email notifications with the signed contract attached.
- Multi-store support with store-level reporting and permissions.
- Keycloak or another OAuth2 provider instead of local users.
- Bulgarian and English UI and contract templates.
