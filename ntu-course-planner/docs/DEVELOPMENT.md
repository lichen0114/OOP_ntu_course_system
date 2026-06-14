# Development Guide

This guide is for developers running, changing, or verifying the NTU AI Course Planner MVP.

## Prerequisites

- Java 21.
- Maven available as `mvn`.
- Node.js and npm compatible with the checked-in `package-lock.json`.
- Docker and Docker Compose for local PostgreSQL.
- A Gemini API key if you want to use plan generation.

## Command Reference

Run commands from `ntu-course-planner/` unless noted.

### Database

Start PostgreSQL:

```bash
docker compose up -d
```

Stop PostgreSQL:

```bash
docker compose down
```

Remove the PostgreSQL volume if you want a fully fresh container data directory:

```bash
docker compose down -v
```

The backend also recreates the schema on startup because JPA is configured with `ddl-auto: create`.

### Backend

Run the API:

```bash
cd backend
GEMINI_API_KEY=your_key mvn spring-boot:run
```

Run backend tests:

```bash
cd backend && mvn test
```

Backend test behavior:

- Uses the `test` Spring profile.
- Uses H2 in PostgreSQL compatibility mode.
- Runs `data.sql` with the in-memory database.
- Mocks `AiScheduleService` in the planner generation service test, so tests do not need a Gemini API key.

### Frontend

Install dependencies:

```bash
cd frontend && npm install
```

Run the dev server:

```bash
cd frontend && npm run dev
```

Run lint:

```bash
cd frontend && npm run lint
```

Build production assets:

```bash
cd frontend && npm run build
```

Start a production build:

```bash
cd frontend && npm run start
```

`next.config.mjs` uses `output: "standalone"` for production builds.

## Database Lifecycle

Local PostgreSQL is defined in `docker-compose.yml`:

- Image: `postgres:16`
- Container: `ntu-course-planner-postgres`
- Database: `ntu_planner`
- User: `ntu`
- Password: `ntu`
- Port mapping: `5432:5432`

The backend runtime config uses:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create
    defer-datasource-initialization: true
  sql:
    init:
      mode: always
```

Practical effect:

- Hibernate recreates tables when the backend starts.
- `data.sql` inserts seed data after schema creation.
- Local app data should be treated as disposable during development.
- The Docker volume keeps the PostgreSQL data directory, but the app schema is still recreated by the backend on startup.

Seed data includes:

- Mock student `id=1`, `Lin Wei`, Information Management, entry year 2026.
- Year 3 Spring exchange semester.
- Default preferences: `09:00` to `17:30`, avoid Friday, max 21 credits.
- 55 seeded catalog courses.
- Course prerequisites and time slots.
- Completed courses and wishlist courses for the mock student.

## Configuration

### Backend Environment

`DATABASE_URL`

- Default: `jdbc:postgresql://localhost:5432/ntu_planner`
- Use this to point the backend at another PostgreSQL instance.

`DATABASE_USERNAME`

- Default: `ntu`
- Database username.

`DATABASE_PASSWORD`

- Default: `ntu`
- Database password.

`GEMINI_API_KEY`

- Default: empty.
- Required for `POST /api/plans/generate`.
- When empty, generation returns `503` with `GEMINI_API_KEY is not configured.`

`GEMINI_MODEL`

- Default: `gemini-3.5-flash`.
- Inserted into the Gemini REST URL:

```text
https://generativelanguage.googleapis.com/v1beta/models/{GEMINI_MODEL}:generateContent
```

### Frontend Environment

`NEXT_PUBLIC_API_BASE_URL`

- Default: `http://localhost:8080/api`.
- Used by `frontend/src/lib/api.ts`.
- Must include the `/api` namespace.

Example:

```bash
cd frontend
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api npm run dev
```

## Testing Strategy

Backend tests currently cover the highest-risk planner logic:

- Time conflict detection.
- Missing prerequisite detection.
- Credit overload detection.
- Missing general education dimensions.
- Exchange semester violations.
- A valid eight-semester schedule.
- Generation orchestration with a mocked AI service and hydrated courses.

No frontend test runner is configured yet. Use these checks for frontend changes:

- `npm run lint`
- `npm run build`
- Manual browser verification for course search, wishlist, preferences, generation, validation, and course moves.

## Troubleshooting

### Backend Cannot Connect to PostgreSQL

Check that the container is running:

```bash
docker compose up -d
```

Confirm the backend environment matches the compose defaults:

- URL: `jdbc:postgresql://localhost:5432/ntu_planner`
- Username: `ntu`
- Password: `ntu`

### Plan Generation Says Gemini Is Not Configured

Set `GEMINI_API_KEY` when starting the backend:

```bash
cd backend
GEMINI_API_KEY=your_key mvn spring-boot:run
```

Other API endpoints can still work without the key.

### Frontend Cannot Reach the Backend

Check that the backend is running on port `8080`.

If you changed the backend URL, set:

```bash
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api
```

The backend CORS config allows `http://localhost:3000` and `http://127.0.0.1:3000`. If Next.js chooses another port, the browser may block API calls until the backend CORS configuration is updated.

### Seed Data Looks Reset

This is expected in the MVP. The backend recreates the schema and reloads `data.sql` on startup.

### Validation Shows Warnings on an Otherwise Usable Plan

Warnings do not make `validation.valid` false. Errors block the plan. Warnings are used for missing required courses, missing GE dimensions, or low-credit non-empty semesters.
