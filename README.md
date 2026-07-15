# YUSBARIX Hatchery Manager — Full-Stack Edition

Spring Boot (Java 17) + PostgreSQL + JWT security on the backend, React (Vite)
on the frontend. This replaces the earlier JavaFX desktop version with a
proper client/server web application while keeping the same domain model:
incubation records, egg types & prices, POS transactions, and Excel (.xlsx)
report generation.

```
hatchery-fullstack/
  backend/    Spring Boot REST API (Java 17, PostgreSQL, Spring Security + JWT, Apache POI)
  frontend/   React 19 + Vite single-page app
  docker-compose.yml   Runs Postgres + backend + frontend together
```

## Architecture at a glance

- **Backend** — `com.yusbarix.hatchery`
  - `model/` — JPA entities: `User`, `EggType`, `IncubationRecord`, `Transaction`
  - `repository/` — Spring Data JPA repositories (date-range queries, etc.)
  - `security/` — `JwtService`, `JwtAuthenticationFilter`, `UserPrincipal`, `UserDetailsServiceImpl`
  - `config/` — `SecurityConfig` (stateless JWT auth + CORS + role rules), `DataSeeder`
  - `service/` — business logic (`AuthService`, `UserService`, `EggTypeService`,
    `IncubationRecordService`, `TransactionService`, `DashboardService`, `ReportService`)
  - `controller/` — REST endpoints
  - `exception/` — centralized error handling (`GlobalExceptionHandler`)
- **Frontend** — `src/`
  - `api/` — axios client with a JWT request interceptor + one module per resource
  - `context/AuthContext.jsx` — login/logout/current-user state (token in `localStorage`)
  - `components/` — `Sidebar`, `Layout`, `Modal`, `ConfirmDialog`, `StatCard`,
    `ProtectedRoute`, `RecordFormModal`
  - `pages/` — `LoginPage`, `DashboardPage`, `RecordsPage`, `EggTypesPage`,
    `TransactionsPage`, `ReportsPage`, `UsersPage`
  - `styles/theme.css` — the same deep-green/gold visual theme as before

## Security model (JWT)

1. `POST /api/auth/login` verifies the username/password (BCrypt) via Spring
   Security's `AuthenticationManager` and returns a signed JWT (HS256) plus
   the user's profile.
2. The frontend stores the token in `localStorage` and attaches it as
   `Authorization: Bearer <token>` on every subsequent request (see
   `src/api/client.js`).
3. `JwtAuthenticationFilter` runs once per request on the backend, validates
   the token, loads the user, and populates the Spring Security context.
4. Endpoints under `/api/users/**` require the `ADMIN` role
   (`SecurityConfig`); everything else under `/api/**` just requires a valid
   token. `/api/auth/**` is public.
5. A 401 response anywhere in the app clears the stored token and redirects
   to `/login` (see the axios response interceptor).

**Change the JWT secret before deploying.** `app.jwt.secret` in
`application.yml` defaults to a placeholder — override it with the
`JWT_SECRET` environment variable (must be a Base64-encoded key, ≥32 bytes for HS256).

## One artifact: `mvn clean package` also builds and bundles the frontend

`backend/pom.xml` now includes the `frontend-maven-plugin`, which:

1. Downloads a self-contained Node/npm into `frontend/node` (no system Node
   required, and it's cached there across `mvn clean` — only `target/` gets wiped).
2. Runs `npm ci` then `npm run build` in `../frontend`, producing `frontend/dist`.
3. Copies `frontend/dist` into `target/classes/static`, so Spring Boot serves
   it automatically as static content.
4. A small `SpaForwardController` forwards any non-`/api` client-side route
   (e.g. a browser refresh on `/records`) back to `index.html` so React
   Router can take over.

So:
```bash
cd backend
mvn clean package
java -jar target/hatchery-backend.jar
```
now gives you **one runnable jar** serving both the API (`/api/**`) and the
web UI (`/`) on port 8080 — no separate frontend server needed. JWT
protection is still fully enforced at the `/api/**` layer; the SPA shell
itself is just static HTML/JS/CSS, so it's served publicly and the app
redirects to `/login` client-side if there's no valid token.

`frontend/.env.production` already points the built app at the relative
`/api` path, which is correct for this same-origin bundled deployment.

**Skip the frontend build** (e.g. for a fast backend-only iteration loop):
```bash
mvn clean package -Dfrontend.skip=true
```
This produces a backend-only jar with no `static/` content — pair it with
`npm run dev` in `frontend/` for local development instead.

The separate `docker-compose.yml` (Postgres + backend + nginx-served
frontend as three containers) still works exactly as before if you prefer
that deployment shape — the two approaches are independent.

## Running everything with Docker Compose (fastest path, multi-container)

```bash
cd hatchery-fullstack
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- PostgreSQL: localhost:5432 (db `hatchery_db`, user `hatchery_user` / `hatchery_pass`)

The backend automatically creates its schema (`spring.jpa.hibernate.ddl-auto:
update`) and seeds a default administrator plus the standard egg types on
first boot.

**Default administrator login:** `admin` / `admin123` — change this
immediately after first login via *User Management → Manage → Reset Password*.

## Running locally without Docker

### 1. PostgreSQL
Create a database and user matching `backend/src/main/resources/application.yml`
(or override via env vars):
```sql
CREATE DATABASE hatchery_db;
CREATE USER hatchery_user WITH PASSWORD 'hatchery_pass';
GRANT ALL PRIVILEGES ON DATABASE hatchery_db TO hatchery_user;
```

### 2. Backend
```bash
cd backend
mvn spring-boot:run
# or: mvn clean package && java -jar target/hatchery-backend.jar
```
Runs on `http://localhost:8080`.

### 3. Frontend
```bash
cd frontend
cp .env.example .env       # VITE_API_BASE_URL=http://localhost:8080/api
npm install
npm run dev
```
Runs on `http://localhost:5173`.

> **Node.js version:** the project uses Vite 5, which works on Node 18+
> (any current LTS is fine). If you ever bump Vite to v7/v8, note that its
> newer "rolldown" bundler requires a much more recent Node (20.12+ for the
> `node:util` `styleText` export it relies on) — that mismatch is a common
> source of a cryptic `SyntaxError: ... does not provide an export named
> 'styleText'` on older Node installs.

## Environment variables (backend)

| Variable | Default | Purpose |
|---|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `5432` / `hatchery_db` | PostgreSQL connection |
| `DB_USERNAME` / `DB_PASSWORD` | `hatchery_user` / `hatchery_pass` | PostgreSQL credentials |
| `JWT_SECRET` | dev placeholder — **override in production** | Base64 HS256 signing key |
| `JWT_EXPIRATION_MS` | `86400000` (24h) | Token lifetime |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated allowed origins |

## API summary

| Method & Path | Auth | Purpose |
|---|---|---|
| `POST /api/auth/login` | Public | Log in, returns JWT |
| `GET/POST/PATCH /api/users` `/api/users/{id}` | Admin only | Register/list/manage staff accounts |
| `POST /api/users/{id}/reset-password` | Admin only | Reset a user's password |
| `GET/POST/PUT/DELETE /api/egg-types` | Authenticated | Egg types & prices CRUD |
| `GET/POST/PUT/DELETE /api/records` | Authenticated | Incubation records CRUD (`?from=&to=` or `?all=true`) |
| `GET/POST/PUT/DELETE /api/transactions` | Authenticated | POS ledger CRUD (`?from=&to=` or `?all=true`) |
| `GET /api/dashboard/summary?from=&to=` | Authenticated | KPI summary for a date range |
| `GET /api/reports/excel?from=&to=` | Authenticated | Downloads the multi-sheet `.xlsx` report |

## Roles

| Capability | Admin | Staff |
|---|:---:|:---:|
| Log in / view dashboard | ✔ | ✔ |
| Add / edit / delete incubation records | ✔ | ✔ |
| Add / edit / delete POS transactions | ✔ | ✔ |
| Manage egg types & prices | ✔ | ✔ |
| Generate Excel reports | ✔ | ✔ |
| Register / manage user accounts | ✔ | ✖ |

## A note on verification in this environment

I built and verified the **frontend** end-to-end in this sandbox: `npm run
build` compiles cleanly and `npx oxlint` reports no errors (one harmless
fast-refresh style warning). I could not run `mvn` for the **backend** here
because this sandbox can't reach Maven Central (only a small allow-list of
package registries is reachable, and Spring Boot isn't available through the
OS package manager). The backend code follows standard, current Spring Boot
3.2 / Spring Security 6 / JJWT 0.12 conventions — the same patterns used in
the earlier JavaFX version's POI report code (which *was* compiled and
runtime-tested) carried over directly into `ReportService`. Please run
`mvn clean package` (or `docker compose up --build`) as the first step on
your machine, where Maven Central is reachable, and let me know if anything
doesn't compile — I'm happy to fix it immediately.

## Extending it further

- Swap `ddl-auto: update` for **Flyway** migrations once the schema stabilizes.
- Add refresh tokens if you want shorter-lived access tokens.
- Add pagination to `/api/records` and `/api/transactions` if the dataset grows large.
- Add per-customer statement sheets to `ReportService`.
