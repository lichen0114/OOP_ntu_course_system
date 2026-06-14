# NTU AI Course Planner MVP

Monorepo for a course-planning workspace with a Next.js frontend and a Spring Boot backend.

## Structure

- `backend/` - Java Spring Boot API, PostgreSQL persistence, deterministic schedule validation, and direct Gemini REST integration.
- `frontend/` - Next.js App Router UI for course search, wishlist management, preferences, AI plan generation, schedule moves, and graduation progress.
- `docker-compose.yml` - Local PostgreSQL for the backend.

## Local Setup

Start PostgreSQL:

```bash
docker compose up -d
```

Run the backend:

```bash
cd backend
GEMINI_API_KEY=your_key mvn spring-boot:run
```

Run the frontend:

```bash
cd frontend
npm install
npm run dev
```

The frontend expects the backend at `http://localhost:8080/api`. Override with `NEXT_PUBLIC_API_BASE_URL` if needed.

## Verification

```bash
cd backend && mvn test
cd frontend && npm run lint && npm run build
```

The backend seeds mock student `id=1`. Schema creation is configured for MVP development and recreates the local schema on startup.
