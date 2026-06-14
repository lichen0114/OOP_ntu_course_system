import type {
  Course,
  CourseCategory,
  GraduationProgress,
  PlanResponse,
  Preference,
  Schedule,
  SemesterRef
} from "@/lib/types";

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api";

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {})
    },
    cache: "no-store"
  });

  if (!response.ok) {
    let message = `Request failed with ${response.status}`;
    try {
      const error = (await response.json()) as { message?: string };
      message = error.message ?? message;
    } catch {
      // Keep the HTTP status message when the backend has no JSON body.
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export function listCourses(query = "", category = "") {
  const params = new URLSearchParams();
  if (query.trim()) params.set("query", query.trim());
  if (category) params.set("category", category);
  const suffix = params.toString() ? `?${params.toString()}` : "";
  return request<Course[]>(`/courses${suffix}`);
}

export function getWishlist(studentId = 1) {
  return request<Course[]>(`/students/${studentId}/wishlist`);
}

export function addWishlistCourse(courseCode: string, studentId = 1) {
  return request<Course[]>(`/students/${studentId}/wishlist/${courseCode}`, { method: "POST" });
}

export function removeWishlistCourse(courseCode: string, studentId = 1) {
  return request<Course[]>(`/students/${studentId}/wishlist/${courseCode}`, { method: "DELETE" });
}

export function getPreferences(studentId = 1) {
  return request<Preference>(`/students/${studentId}/preferences`);
}

export function updatePreferences(preference: Preference, studentId = 1) {
  return request<Preference>(`/students/${studentId}/preferences`, {
    method: "PUT",
    body: JSON.stringify(preference)
  });
}

export function getGraduationProgress(studentId = 1) {
  return request<GraduationProgress>(`/students/${studentId}/graduation-progress`);
}

export function emptySchedule(studentId = 1) {
  return request<Schedule>(`/plans/empty?studentId=${studentId}`);
}

export function generatePlan(note: string, studentId = 1) {
  return request<PlanResponse>("/plans/generate", {
    method: "POST",
    body: JSON.stringify({ studentId, note })
  });
}

export function validatePlan(schedule: Schedule) {
  return request<PlanResponse>("/plans/validate", {
    method: "POST",
    body: JSON.stringify(schedule)
  });
}

export function moveCourse(
  schedule: Schedule,
  courseCode: string,
  sourceSemester: SemesterRef,
  targetSemester: SemesterRef,
  studentId = 1
) {
  return request<PlanResponse>("/plans/move-course", {
    method: "PUT",
    body: JSON.stringify({ studentId, courseCode, sourceSemester, targetSemester, schedule })
  });
}

export const courseCategories: Array<{ value: CourseCategory | ""; label: string }> = [
  { value: "", label: "All" },
  { value: "REQUIRED", label: "Required" },
  { value: "ELECTIVE", label: "Elective" },
  { value: "GENERAL_EDUCATION", label: "GE" },
  { value: "PE", label: "PE" },
  { value: "LANGUAGE", label: "Language" }
];
