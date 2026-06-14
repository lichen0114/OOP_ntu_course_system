# API Reference

This document describes the REST API implemented by the Spring Boot backend. The frontend API client in `frontend/src/lib/api.ts` uses the same routes and types.

## Base URL

Local backend base URL:

```text
http://localhost:8080/api
```

The frontend defaults to this value through `NEXT_PUBLIC_API_BASE_URL`.

## Error Responses

The global exception handler returns JSON errors with this shape:

| Field | Type | Description |
| --- | --- | --- |
| `status` | number | HTTP status code. |
| `message` | string | User-readable error message. |
| `timestamp` | string | Server timestamp serialized from `Instant`. |

Example shape:

```json
{
  "status": 404,
  "message": "Unknown course code: IM9999",
  "timestamp": "2026-06-14T00:00:00Z"
}
```

Common cases:

- Unknown course code: `404`.
- Unknown student id: `404`.
- Invalid JSON or unreadable request payload: `400`.
- Missing required move-course fields: `400`.
- Missing `GEMINI_API_KEY` for plan generation: `503`.
- Gemini upstream failure or invalid Gemini response: `502`.
- Unexpected server error: `500`.

## Endpoints

### Courses

#### `GET /courses`

Returns catalog courses sorted by course code.

Query parameters:

| Name | Type | Required | Description |
| --- | --- | --- | --- |
| `query` | string | No | Case-insensitive substring match against course code or title. |
| `category` | `CourseCategory` | No | Exact category filter. |

Response: `Course[]`.

#### `GET /courses/{code}`

Returns one course by course code.

Path parameters:

| Name | Type | Description |
| --- | --- | --- |
| `code` | string | Course code, such as `IM1003`. |

Response: `Course`.

Errors:

- `404` when the course code is not in the catalog.

### Wishlist

All wishlist routes use a student id in the path. The seeded UI uses `studentId=1`.

#### `GET /students/{studentId}/wishlist`

Returns the student's wishlist as catalog course objects sorted by course code.

Response: `Course[]`.

#### `POST /students/{studentId}/wishlist/{courseCode}`

Adds a course to the student's wishlist and returns the updated wishlist.

Response: `Course[]`.

Errors:

- `404` when the student id is unknown.
- `404` when the course code is unknown.

#### `DELETE /students/{studentId}/wishlist/{courseCode}`

Removes a course from the student's wishlist and returns the updated wishlist. Removing a course that is not currently on the wishlist is allowed.

Response: `Course[]`.

Errors:

- `404` when the student id is unknown.

### Preferences

#### `GET /students/{studentId}/preferences`

Returns saved planner preferences for a student.

If no `Preference` row exists, the backend returns defaults derived from the student profile:

- `preferredStartTime`: `09:00`
- `preferredEndTime`: `17:30`
- `avoidFriday`: `false`
- `maxCreditsPerSemester`: the student's max credit limit

Response: `Preference`.

#### `PUT /students/{studentId}/preferences`

Updates planner preferences for a student.

Request body: `Preference`.

Behavior:

- The path `studentId` is the student being updated.
- Blank `preferredStartTime` falls back to `09:00`.
- Blank `preferredEndTime` falls back to `17:30`.
- Non-positive `maxCreditsPerSemester` falls back to the student's max credit limit.

Response: saved `Preference`.

Errors:

- `404` when the student id is unknown.

### Graduation Progress

#### `GET /students/{studentId}/graduation-progress`

Returns progress based on the student's completed course set and wishlist.

Response: `GraduationProgress`.

The current service computes:

- Completed credits from courses in `student_completed_courses`.
- Wishlist credits from courses in `student_wishlist`.
- Required-course completion against all catalog courses with category `REQUIRED`.
- Completed and missing general education dimensions from completed courses only.

Errors:

- `404` when the student id is unknown.

### Plans

#### `GET /plans/empty`

Returns an empty eight-semester schedule.

Query parameters:

| Name | Type | Required | Default | Description |
| --- | --- | --- | --- | --- |
| `studentId` | number | No | `1` | Student id assigned to the returned schedule. |

Response: `Schedule`.

The response includes Year 1 through Year 4, each with `FALL` and `SPRING`, no courses, and `totalCredits` of `0`.

#### `POST /plans/generate`

Generates a plan with Gemini, hydrates the course codes into course DTOs, and validates the result.

Request body: `GeneratePlanRequest`.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `studentId` | number | No | Defaults to `1` when omitted or null. |
| `note` | string | No | Free-text planning note included in the Gemini prompt. |

Response: `PlanResponse`.

Behavior:

- Sends only unblocked catalog courses to Gemini.
- Includes saved preferences in the prompt.
- Requests JSON with `semesters`, `year`, `term`, and `courseCodes`.
- Hydrates returned course codes into full `Course` objects.
- Runs Java validation after hydration.

Errors:

- `503` when `GEMINI_API_KEY` is not configured.
- `502` when Gemini fails, times out, returns non-2xx, or returns an invalid schedule payload.
- `404` when the student id is unknown while loading preferences or validating.

#### `POST /plans/validate`

Hydrates and validates a submitted schedule.

Request body: `Schedule`.

Response: `PlanResponse`.

Behavior:

- Defaults `studentId` to `1` when omitted or null.
- If a semester has non-empty `courseCodes`, those codes are used.
- Otherwise, if the semester has `courses`, their `code` values are used.
- Unknown course codes stay in `courseCodes` but are omitted from hydrated `courses` and reported as validation errors.
- Semesters are returned sorted by year, then `FALL` before `SPRING`.

#### `PUT /plans/move-course`

Moves one course from a source semester to a target semester, hydrates the updated schedule, and validates it.

Request body: `MoveCourseRequest`.

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `studentId` | number | No | Defaults to request schedule student id, then `1`. |
| `courseCode` | string | Yes | Course code to move. |
| `sourceSemester` | `SemesterRef` | Yes | Semester to remove the course from. |
| `targetSemester` | `SemesterRef` | Yes | Semester to add the course to. |
| `schedule` | `Schedule` | Yes | Current schedule state. |

Response: `PlanResponse`.

Behavior:

- Removes the course from the source semester if present.
- Adds the course to the target semester if it is not already present.
- Creates the target semester if it does not exist in the submitted schedule.
- Hydrates and validates the updated schedule.

Errors:

- `400` when `schedule`, `courseCode`, `sourceSemester`, or `targetSemester` is missing.

## DTOs and Types

The backend DTO records and frontend TypeScript interfaces use the same JSON field names.

### `Course`

| Field | Type | Description |
| --- | --- | --- |
| `code` | string | Unique course code. |
| `title` | string | Course title. |
| `category` | `CourseCategory` | Catalog category. |
| `generalEducationDimension` | `GeneralEducationDimension` or null | GE dimension when the course fulfills one. |
| `credits` | number | Credit count. |
| `semesterOffered` | `SemesterOffered` | Offering term. |
| `description` | string | Catalog description. |
| `blocked` | boolean | Whether planner validation should reject the course. |
| `blockingReason` | string or null | Reason shown when `blocked` is true. |
| `prerequisiteCodes` | string[] | Course codes that must be completed in prior semesters or already completed. Java stores this as a set; JSON clients receive an array. |
| `timeSlots` | `TimeSlot[]` | Scheduled meeting times. |

### `TimeSlot`

| Field | Type | Description |
| --- | --- | --- |
| `dayOfWeek` | string | Uppercase weekday name, such as `MONDAY`. |
| `startTime` | string | Local time in `HH:mm` format. |
| `endTime` | string | Local time in `HH:mm` format. |

### `Preference`

| Field | Type | Description |
| --- | --- | --- |
| `studentId` | number | Student id. |
| `preferredStartTime` | string | Preferred earliest class time in `HH:mm` format. |
| `preferredEndTime` | string | Preferred latest class end time in `HH:mm` format. |
| `avoidFriday` | boolean | Whether the AI prompt should try to avoid Friday classes. |
| `maxCreditsPerSemester` | number | Preferred credit cap used with the student's hard max limit. |

### `Schedule`

| Field | Type | Description |
| --- | --- | --- |
| `studentId` | number | Student id used for validation. |
| `semesters` | `SemesterPlan[]` | Planned semesters. |

### `SemesterPlan`

| Field | Type | Description |
| --- | --- | --- |
| `year` | number | Academic year number, expected as `1` through `4` for the default plan. |
| `term` | `Term` | `FALL` or `SPRING`. |
| `courseCodes` | string[] | Planned course codes. |
| `courses` | `Course[]` | Hydrated course objects returned by the backend. |
| `totalCredits` | number | Sum of hydrated course credits for the semester. |

### `SemesterRef`

| Field | Type | Description |
| --- | --- | --- |
| `year` | number | Academic year number. |
| `term` | `Term` | Semester term. |

### `ValidationResult`

| Field | Type | Description |
| --- | --- | --- |
| `valid` | boolean | True when there are no validation errors. Warnings do not make the plan invalid. |
| `errors` | string[] | Hard validation failures. |
| `warnings` | string[] | Graduation or load warnings. |
| `totalCredits` | number | Credits from planned courses in the submitted schedule. |
| `missingRequiredCourses` | string[] | Required catalog courses not completed or planned. |
| `missingGeneralEducationDimensions` | `GeneralEducationDimension[]` | GE dimensions not completed or planned. |

### `PlanResponse`

| Field | Type | Description |
| --- | --- | --- |
| `schedule` | `Schedule` | Hydrated schedule. |
| `validation` | `ValidationResult` | Validation result for the schedule. |

### `GraduationProgress`

| Field | Type | Description |
| --- | --- | --- |
| `completedCredits` | number | Credits from completed courses. |
| `wishlistCredits` | number | Credits from wishlist courses. |
| `requiredCourseCount` | number | Number of required courses in the catalog. |
| `completedRequiredCourseCount` | number | Required courses already completed. |
| `missingRequiredCourses` | string[] | Required courses not yet completed. |
| `completedGeneralEducationDimensions` | `GeneralEducationDimension[]` | GE dimensions represented by completed courses. |
| `missingGeneralEducationDimensions` | `GeneralEducationDimension[]` | GE dimensions not represented by completed courses. |

## Enum Values

### `CourseCategory`

- `REQUIRED`
- `ELECTIVE`
- `GENERAL_EDUCATION`
- `PE`
- `LANGUAGE`

### `GeneralEducationDimension`

- `HUMANITIES`
- `SOCIAL_SCIENCE`
- `NATURAL_SCIENCE`
- `QUANTITATIVE_REASONING`

### `SemesterOffered`

- `FALL`
- `SPRING`
- `BOTH`

### `Term`

- `FALL`
- `SPRING`
