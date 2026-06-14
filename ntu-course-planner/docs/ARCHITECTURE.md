# Architecture

NTU AI Course Planner is a monorepo with a Spring Boot API and a Next.js App Router frontend. The backend owns catalog data, student state, AI plan generation, schedule hydration, and validation. The frontend presents the workspace and calls the API directly from client components.

## Backend Overview

Backend package root: `backend/src/main/java/com/ntu/planner`.

| Package | Responsibility |
| --- | --- |
| `controller` | HTTP route definitions under `/api`. Controllers are thin and delegate to services. |
| `service` | Application behavior: course search, wishlist updates, preferences, progress, AI generation, hydration, moves, and validation. |
| `repository` | Spring Data JPA repositories for courses, preferences, semester plans, and student profiles. |
| `entity` | JPA persistence model for catalog, student, preference, time slot, and semester plan data. |
| `dto` | API request and response records serialized as JSON. |
| `enums` | Shared domain values for course category, GE dimension, semester offering, and term. |
| `config` | Web configuration, currently local CORS for `/api/**`. |
| `exception` | `ApiException` and global JSON error responses. |

Main service responsibilities:

- `CourseService`: filters and sorts catalog courses, resolves course codes, maps entities to DTOs.
- `WishlistService`: reads and mutates the student's wishlist.
- `PreferenceService`: reads and saves planner preferences with defaults.
- `GraduationProgressService`: computes completed credits, wishlist credits, required-course progress, and completed GE dimensions from seeded student data.
- `GeminiScheduleService`: builds the Gemini prompt and schema request, calls the Gemini REST API, and parses the returned JSON schedule.
- `SchedulePlannerService`: coordinates generation, validation, empty schedules, course moves, and course-code hydration.
- `ScheduleValidationService`: validates a hydrated or submitted schedule against student, course, term, time, and graduation rules.
- `CourseMapper`: converts `Course` entities to `CourseDto` records including time slots.

## Frontend Overview

Frontend source root: `frontend/src`.

| Path | Responsibility |
| --- | --- |
| `app/layout.tsx` | Root layout and shared app shell. |
| `app/page.tsx` | Workspace home with links to the main tools. |
| `app/courses/page.tsx` | Course catalog route. |
| `app/preferences/page.tsx` | Planner preferences route. |
| `app/plan/page.tsx` | Eight-semester plan route. |
| `components/AppShell.tsx` | Persistent sidebar navigation and backend/API status text. |
| `components/CourseSearch.tsx` | Catalog search, category filtering, and wishlist add/remove controls. |
| `components/PreferencesForm.tsx` | Preference loading and saving. |
| `components/PlanBoard.tsx` | Empty schedule loading, generation, validation, and course move controls. |
| `components/ProgressPanel.tsx` | Graduation progress and validation messages. |
| `components/StatusBadge.tsx` | Shared badge styling. |
| `lib/api.ts` | Browser API client and category labels. |
| `lib/types.ts` | TypeScript types matching backend DTOs. |

The frontend uses client components for interactive screens. API calls are made with `fetch`, `cache: "no-store"`, and JSON request/response bodies. Failed API responses are converted into JavaScript `Error` objects using the backend `message` field when available.

## Data Model

### Course Catalog

`Course` stores catalog data:

- Unique `code` and display `title`.
- `category`: required, elective, general education, PE, or language.
- Optional `generalEducationDimension`.
- `credits`.
- `semesterOffered`: fall, spring, or both.
- Description.
- `blocked` and optional `blockingReason`.
- Prerequisite course codes through `course_prerequisites`.
- Meeting times through child `TimeSlot` rows.

### Student Profile

`StudentProfile` stores the seeded mock student:

- `id`, `name`, `department`, and `entryYear`.
- Optional exchange semester as `exchangeYear` and `exchangeTerm`.
- Min and max credit limits.
- Completed course codes through `student_completed_courses`.
- Wishlist course codes through `student_wishlist`.

The seed data creates student `id=1`, an Information Management student with Year 3 Spring marked as exchange.

### Preferences

`Preference` is one-to-one with a student and stores:

- Preferred start time.
- Preferred end time.
- Whether to avoid Friday classes.
- Preferred maximum credits per semester.

If no preference row exists, `PreferenceService` returns a DTO with default times and the student's max credit limit.

### Semester Plans

`SemesterPlan` is a persisted entity with `studentId`, `yearNumber`, `term`, `totalCredits`, and course codes. The current planning API works primarily with submitted `ScheduleDto` values instead of relying on persisted semester plans.

`ScheduleDto` contains:

- `studentId`
- `semesters`

Each `SemesterPlanDto` contains:

- `year`
- `term`
- `courseCodes`
- hydrated `courses`
- `totalCredits`

Hydration means converting course codes into catalog `CourseDto` objects and recomputing semester credits.

## Planner Flow

### Empty Schedule

`GET /api/plans/empty` returns eight semesters:

- Year 1 Fall
- Year 1 Spring
- Year 2 Fall
- Year 2 Spring
- Year 3 Fall
- Year 3 Spring
- Year 4 Fall
- Year 4 Spring

Each semester starts with no courses and `0` credits.

### AI Generation

`POST /api/plans/generate` flows through `SchedulePlannerService`:

1. Resolve the request student id, defaulting to `1`.
2. Load all catalog courses.
3. Filter out blocked courses before sending the catalog to Gemini.
4. Load the student's preferences.
5. Call `AiScheduleService`, implemented by `GeminiScheduleService`.
6. Build a Gemini prompt with the student id, preferences, optional note, and course catalog.
7. Ask Gemini for JSON using a response schema with `semesters`, `year`, `term`, and `courseCodes`.
8. Parse the Gemini response into `ScheduleDto`.
9. Hydrate course codes into full course DTOs and semester credit totals.
10. Run Java validation and return `PlanResponseDto`.

The AI proposes course placement, but the backend validation result is what the UI uses to mark a plan valid or blocked.

### Validation

`POST /api/plans/validate` accepts a schedule, hydrates it, sorts semesters by year and term, and returns the hydrated schedule plus validation result.

When a semester has `courseCodes`, the backend uses them. When `courseCodes` is empty and `courses` is present, it derives codes from `courses`.

### Course Moves

`PUT /api/plans/move-course` accepts the current schedule, a course code, source semester, and target semester. It removes the course code from the source semester, adds it to the target semester if needed, creates the target semester if it is missing, hydrates the result, validates it, and returns a new `PlanResponseDto`.

The frontend exposes this as earlier/later arrow buttons on each planned course.

## Validation Rules

`ScheduleValidationService` runs these rules.

### Student Resolution

The schedule student id defaults to `1` when omitted. The student must exist or validation returns a `404` API error.

### Exchange Semester

If a semester matches the student's `exchangeYear` and `exchangeTerm`, local NTU courses are not allowed in that semester. For seeded student `id=1`, Year 3 Spring is the exchange semester.

### Unknown Courses

Any course code in the schedule that is not in the catalog becomes a validation error.

### Blocked Courses

Any course with `blocked=true` becomes a validation error. The error includes the blocking reason when present.

### Semester Offering

A course can be scheduled only in an allowed term:

- `FALL` courses only in `FALL`.
- `SPRING` courses only in `SPRING`.
- `BOTH` courses in either term.

### Prerequisites

Each prerequisite code must already be in the student's completed courses or in a prior planned semester. A prerequisite in the same semester does not satisfy the rule.

### Credit Limits

The hard max for validation is:

```text
min(student.maxCreditsPerSemester, preference.maxCreditsPerSemester)
```

If a semester exceeds that limit, validation adds an error.

If a non-empty semester is below the student's `minCreditsPerSemester`, validation adds a warning.

### Time Conflicts

Within each semester, time slots conflict when they are on the same `dayOfWeek` and their time ranges overlap.

### Required Courses

The validator compares all catalog courses with category `REQUIRED` against the union of completed and planned courses. Missing required courses are included in `missingRequiredCourses` and produce a warning.

### General Education Dimensions

The validator compares completed and planned GE dimensions against all `GeneralEducationDimension` enum values. Missing dimensions are included in `missingGeneralEducationDimensions` and produce a warning.

`GraduationProgressService` uses a narrower view for the progress panel: it counts completed GE dimensions from completed courses only, not planned courses.

## Runtime Configuration

`backend/src/main/resources/application.yml` defines:

- Server port `8080`.
- PostgreSQL defaults for `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`.
- JPA `ddl-auto: create`.
- SQL init mode `always`, so `data.sql` runs on startup.
- Gemini API key and model properties.

`backend/src/test/resources/application-test.yml` swaps PostgreSQL for in-memory H2 and also runs seed SQL during tests.

`frontend/src/lib/api.ts` reads `NEXT_PUBLIC_API_BASE_URL`, defaulting to `http://localhost:8080/api`.
