# User Guide

This guide explains how to use the NTU AI Course Planner MVP from the browser UI.

## What the App Uses

The current app is built around seeded mock student `id=1`.

The mock student:

- Is an Information Management student.
- Has completed a seeded set of courses.
- Has a seeded wishlist.
- Has Year 3 Spring marked as an exchange semester.
- Has saved preferences for class time window, Friday avoidance, and max credits.

There is no login or student switcher in the MVP.

## Workspace

Open the frontend dev server, usually:

```text
http://localhost:3000
```

The workspace home links to three main tools:

- Course Catalog
- Preferences
- Plan Board

The sidebar stays visible across the app and shows that the UI is built for student `1` and the `/api` backend namespace.

## Course Search

Open `Courses` from the sidebar.

Use the search box to filter by:

- Course code, such as `IM1003`.
- Course title text.

Use the category dropdown to filter by:

- Required
- Elective
- GE
- PE
- Language

Each course card shows:

- Course code and title.
- Category.
- Credit count.
- Semester offering.
- GE dimension when applicable.
- Prerequisites when present.
- Time slots.
- Blocked status when applicable.

## Wishlist

The wishlist panel appears on the course search page.

Use the plus button on a course card to add the course to the wishlist. Use the minus button to remove it. The backend returns the updated wishlist after each change.

Wishlist credits appear in the progress panel on the plan board. The wishlist also gives the user a lightweight way to curate interesting courses before generating or validating a plan.

## Preferences

Open `Preferences` from the sidebar.

You can set:

- Preferred start time.
- Preferred end time.
- Max credits per semester.
- Whether to avoid Friday classes.

Save writes the preferences for mock student `id=1`.

These preferences are included in the AI generation prompt. The Java validator also uses the max credit preference, capped by the student's profile max.

## Plan Board

Open `Plan` from the sidebar.

On load, the board starts with an empty eight-semester schedule:

- Year 1 Fall and Spring
- Year 2 Fall and Spring
- Year 3 Fall and Spring
- Year 4 Fall and Spring

Year 3 Spring is marked as exchange for the seeded student.

### Generate a Plan

Edit the generation note if needed, then choose `Generate`.

The backend sends the seeded catalog, saved preferences, and note to Gemini. Gemini returns course codes by semester. The backend then hydrates those codes into full course data and validates the plan.

Generation requires `GEMINI_API_KEY` on the backend. If the key is missing, the UI shows the backend error message.

### Validate a Plan

Choose `Validate` to re-run backend validation on the current schedule.

Validation checks for:

- Missing prerequisites.
- Courses scheduled in the wrong term.
- Courses placed in the exchange semester.
- Time conflicts.
- Semester credit overloads.
- Low-credit non-empty semesters.
- Missing required courses.
- Missing GE dimensions.
- Unknown or blocked course codes.

Errors make the plan blocked. Warnings explain remaining graduation or workload concerns but do not make the plan invalid.

### Move Courses Between Semesters

Each planned course has left and right arrow buttons:

- Left moves the course to the previous semester.
- Right moves the course to the next semester.

After a move, the backend returns a hydrated and revalidated plan. This means a move can immediately create or clear validation messages.

## Progress Panel

The plan board includes a progress panel.

Before validation, it shows seeded graduation progress:

- Completed credits.
- Wishlist credits.
- Required course completion count.

After validation, it also shows:

- Whether the current plan is valid or blocked.
- Validation errors.
- Validation warnings.
- Missing GE dimensions.

Completed progress is based on the mock student's seeded completed courses. Validation looks at completed plus planned courses when deciding whether required courses and GE dimensions are still missing.

## Current MVP Limitations

- The app only supports the seeded mock student `id=1`.
- There is no authentication, account management, or multi-student workflow.
- The catalog is seeded from `data.sql`; it is not synchronized with a live NTU system.
- Local development recreates the database schema on backend startup.
- AI generation depends on Gemini availability and on the model returning the expected JSON shape.
- The AI can propose a flawed plan; the backend validator is expected to catch hard rule violations.
- Course moves are limited to moving one course earlier or later from the plan board.
- The frontend has no automated test runner yet.
- CORS is configured for the default local frontend origins on port `3000`.
