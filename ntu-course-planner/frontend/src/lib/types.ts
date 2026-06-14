export type CourseCategory = "REQUIRED" | "ELECTIVE" | "GENERAL_EDUCATION" | "PE" | "LANGUAGE";
export type GeneralEducationDimension =
  | "HUMANITIES"
  | "SOCIAL_SCIENCE"
  | "NATURAL_SCIENCE"
  | "QUANTITATIVE_REASONING";
export type SemesterOffered = "FALL" | "SPRING" | "BOTH";
export type Term = "FALL" | "SPRING";

export interface TimeSlot {
  dayOfWeek: string;
  startTime: string;
  endTime: string;
}

export interface Course {
  code: string;
  title: string;
  category: CourseCategory;
  generalEducationDimension: GeneralEducationDimension | null;
  credits: number;
  semesterOffered: SemesterOffered;
  description: string;
  blocked: boolean;
  blockingReason: string | null;
  prerequisiteCodes: string[];
  timeSlots: TimeSlot[];
}

export interface Preference {
  studentId: number;
  preferredStartTime: string;
  preferredEndTime: string;
  avoidFriday: boolean;
  maxCreditsPerSemester: number;
}

export interface SemesterPlan {
  year: number;
  term: Term;
  courseCodes: string[];
  courses: Course[];
  totalCredits: number;
}

export interface Schedule {
  studentId: number;
  semesters: SemesterPlan[];
}

export interface ValidationResult {
  valid: boolean;
  errors: string[];
  warnings: string[];
  totalCredits: number;
  missingRequiredCourses: string[];
  missingGeneralEducationDimensions: GeneralEducationDimension[];
}

export interface PlanResponse {
  schedule: Schedule;
  validation: ValidationResult;
}

export interface SemesterRef {
  year: number;
  term: Term;
}

export interface GraduationProgress {
  completedCredits: number;
  wishlistCredits: number;
  requiredCourseCount: number;
  completedRequiredCourseCount: number;
  missingRequiredCourses: string[];
  completedGeneralEducationDimensions: GeneralEducationDimension[];
  missingGeneralEducationDimensions: GeneralEducationDimension[];
}
