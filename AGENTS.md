# Repository Guidelines

## Project Structure & Module Organization

This repository contains one application in `ntu-course-planner/`. The backend is a Java 21 Spring Boot API in `backend/src/main/java/com/ntu/planner`, organized by `controller`, `service`, `repository`, `entity`, `dto`, `enums`, `config`, and `exception`. Backend tests live in `backend/src/test/java`; seed data and runtime configuration are in `backend/src/main/resources`.

The frontend is a Next.js App Router project in `frontend/src`. Routes live under `frontend/src/app`, reusable UI under `frontend/src/components`, and API/types helpers under `frontend/src/lib`.

## Build, Test, and Development Commands

Run commands from `ntu-course-planner/` unless noted.

- `docker compose up -d`: starts local PostgreSQL on port 5432.
- `cd backend && GEMINI_API_KEY=your_key mvn spring-boot:run`: runs the API on port 8080.
- `cd backend && mvn test`: runs Spring/JUnit tests with the test profile and H2.
- `cd frontend && npm install`: installs frontend dependencies from `package-lock.json`.
- `cd frontend && npm run dev`: starts the Next.js dev server.
- `cd frontend && npm run lint`: runs ESLint with zero warnings allowed.
- `cd frontend && npm run build`: creates a production Next.js build.

## Coding Style & Naming Conventions

Use 4-space indentation for Java and 2-space indentation for TypeScript/TSX. Keep Java classes in the `com.ntu.planner` package tree and suffix Spring components by role, such as `CourseController`, `CourseService`, and `CourseRepository`. DTOs use the `Dto` suffix.

For React, use PascalCase component files and exported components, for example `CourseSearch.tsx`. Keep shared types in `frontend/src/lib/types.ts` and API calls in `frontend/src/lib/api.ts`. Prefer existing CSS utility classes and component patterns.

## Testing Guidelines

Backend tests use JUnit 5, Spring Boot Test, AssertJ, and the `test` Spring profile. Name test classes `*Test.java` and test methods as behavior descriptions, such as `detectsTimeConflict`. Add focused service tests for planner, validation, and mapping logic. No frontend test runner is configured yet; use lint and build for verification.

## Commit & Pull Request Guidelines

The Git history has no commits yet, so no repository-specific commit convention is established. Use short, imperative commit subjects, for example `Add schedule validation test`, and keep unrelated changes separate.

Pull requests should include a concise summary, verification commands, linked issues when available, and screenshots for UI changes. Mention environment or database changes explicitly.

## Security & Configuration Tips

Do not commit secrets. Configure `GEMINI_API_KEY`, `GEMINI_MODEL`, `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, and `NEXT_PUBLIC_API_BASE_URL` through the environment. Local JPA uses `ddl-auto: create`, so expect schema recreation during development.
