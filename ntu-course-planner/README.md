# NTU AI Course Planner MVP

NTU AI Course Planner is a course-planning workspace for a seeded NTU Information Management student profile. It combines a searchable course catalog, wishlist, planning preferences, AI-assisted eight-semester plan generation, and deterministic Java validation.

The app is intentionally scoped as an MVP. It uses mock student `id=1`, a PostgreSQL seed catalog, a Spring Boot API, and a Next.js frontend. Plan generation calls Gemini directly over REST, then the backend hydrates the returned course codes and validates the schedule before the UI displays it.

## Features

- Search seeded NTU courses by course code or title.
- Filter catalog results by course category.
- Add and remove courses from the mock student's wishlist.
- Save planning preferences for class time window, Friday avoidance, and semester credit cap.
- Generate an eight-semester plan with Gemini using the catalog, saved preferences, and a free-text note.
- Validate plans after generation or manual course moves.
- Move planned courses earlier or later by semester from the plan board.
- Track completed credits, wishlist credits, required course progress, and missing general education dimensions.

## Tech Stack

- Backend: Java 21, Spring Boot 3.4.5, Spring Web, Spring Data JPA, Spring Validation.
- Database: PostgreSQL 16 for local development, H2 for backend tests.
- AI integration: direct Gemini REST call through Java `HttpClient`.
- Frontend: Next.js 15 App Router, React 19, TypeScript, Tailwind CSS, lucide-react icons.
- Tooling: Maven, npm, Docker Compose, ESLint.

## Repository Structure

```text
ntu-course-planner/
  backend/
    src/main/java/com/ntu/planner/
      config/          CORS and Spring configuration
      controller/      REST API controllers
      dto/             API request and response records
      entity/          JPA entities
      enums/           Shared enum values
      exception/       API error handling
      repository/      Spring Data repositories
      service/         Planner, validation, catalog, preference, and AI logic
    src/main/resources/
      application.yml  Runtime configuration
      data.sql         Seed student, preferences, catalog, prerequisites, and time slots
    src/test/          Spring Boot service tests using the test profile and H2
  frontend/
    src/app/           App Router routes
    src/components/    Reusable UI components
    src/lib/           API client and shared TypeScript types
  docs/                API, architecture, development, and user guide docs
  docker-compose.yml   Local PostgreSQL service
```

## Local Setup

Run commands from `ntu-course-planner/` unless noted.

### 1. Start PostgreSQL

```bash
docker compose up -d
```

This starts PostgreSQL 16 on `localhost:5432` with:

- Database: `ntu_planner`
- User: `ntu`
- Password: `ntu`

### 2. Run the Backend

```bash
cd backend
GEMINI_API_KEY=your_key mvn spring-boot:run
```

The backend runs on `http://localhost:8080`. API routes are under `/api`.

`GEMINI_API_KEY` is required only for AI plan generation. The catalog, wishlist, preferences, empty schedule, validation, and progress endpoints can run without it. Without a key, `POST /api/plans/generate` returns a service-unavailable error.

### 3. Run the Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend uses `http://localhost:8080/api` by default. Next.js normally serves the UI at `http://localhost:3000`, which is the origin allowed by the backend CORS configuration.

## Environment Variables

### Backend

| Variable | Required | Default | Purpose |
| --- | --- | --- | --- |
| `DATABASE_URL` | No | `jdbc:postgresql://localhost:5432/ntu_planner` | JDBC URL for the runtime database. |
| `DATABASE_USERNAME` | No | `ntu` | Database username. |
| `DATABASE_PASSWORD` | No | `ntu` | Database password. |
| `GEMINI_API_KEY` | For generation | Empty | API key used by `POST /api/plans/generate`. |
| `GEMINI_MODEL` | No | `gemini-3.5-flash` | Gemini model name inserted into the REST endpoint path. |

### Frontend

| Variable | Required | Default | Purpose |
| --- | --- | --- | --- |
| `NEXT_PUBLIC_API_BASE_URL` | No | `http://localhost:8080/api` | Browser-visible base URL for API calls. |

## Verification

Backend tests:

```bash
cd backend && mvn test
```

Frontend lint:

```bash
cd frontend && npm run lint
```

Frontend production build:

```bash
cd frontend && npm run build
```

## MVP Assumptions

- The app uses seeded mock student `id=1`; there is no login or user selection.
- `data.sql` seeds the course catalog, prerequisites, time slots, completed courses, wishlist, and preferences.
- Local JPA uses `ddl-auto: create`, so the schema is recreated when the backend starts.
- Plan generation depends on Gemini returning JSON with semester objects and course codes.
- Java validation is the source of truth after generation and after course moves.
- The frontend has no test runner configured yet; use lint and build for frontend verification.
- The backend CORS configuration allows the local frontend origins `http://localhost:3000` and `http://127.0.0.1:3000`.

## Documentation

- [API Reference](docs/API.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Development Guide](docs/DEVELOPMENT.md)
- [User Guide](docs/USER_GUIDE.md)
