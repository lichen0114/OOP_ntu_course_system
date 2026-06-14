"use client";

import { emptySchedule, generatePlan, getGraduationProgress, moveCourse, validatePlan } from "@/lib/api";
import type { GraduationProgress, PlanResponse, Schedule, SemesterPlan, SemesterRef, ValidationResult } from "@/lib/types";
import { ArrowLeft, ArrowRight, Bot, RefreshCw, ShieldCheck } from "lucide-react";
import { useEffect, useMemo, useState } from "react";
import { ProgressPanel } from "./ProgressPanel";
import { StatusBadge } from "./StatusBadge";

function termLabel(term: string) {
  return term === "FALL" ? "Fall" : "Spring";
}

function semesterIndex(semester: SemesterPlan) {
  return (semester.year - 1) * 2 + (semester.term === "FALL" ? 0 : 1);
}

function semesterAt(index: number): SemesterRef | null {
  if (index < 0 || index > 7) return null;
  return {
    year: Math.floor(index / 2) + 1,
    term: index % 2 === 0 ? "FALL" : "SPRING"
  };
}

export function PlanBoard() {
  const [schedule, setSchedule] = useState<Schedule | null>(null);
  const [validation, setValidation] = useState<ValidationResult | null>(null);
  const [progress, setProgress] = useState<GraduationProgress | null>(null);
  const [note, setNote] = useState("Prefer AI and design electives, keep exchange semester empty.");
  const [busy, setBusy] = useState("");
  const [error, setError] = useState("");

  const totalCredits = useMemo(
    () => schedule?.semesters.reduce((total, semester) => total + (semester.totalCredits ?? 0), 0) ?? 0,
    [schedule]
  );

  useEffect(() => {
    Promise.all([emptySchedule(), getGraduationProgress()])
      .then(([empty, graduation]) => {
        setSchedule(empty);
        setProgress(graduation);
      })
      .catch((loadError) => setError(loadError instanceof Error ? loadError.message : "Unable to load planner."));
  }, []);

  function applyResponse(response: PlanResponse) {
    setSchedule(response.schedule);
    setValidation(response.validation);
  }

  async function runGenerate() {
    setBusy("generate");
    setError("");
    try {
      applyResponse(await generatePlan(note));
    } catch (generateError) {
      setError(generateError instanceof Error ? generateError.message : "Plan generation failed.");
    } finally {
      setBusy("");
    }
  }

  async function runValidate() {
    if (!schedule) return;
    setBusy("validate");
    setError("");
    try {
      applyResponse(await validatePlan(schedule));
    } catch (validateError) {
      setError(validateError instanceof Error ? validateError.message : "Validation failed.");
    } finally {
      setBusy("");
    }
  }

  async function shiftCourse(courseCode: string, source: SemesterPlan, direction: -1 | 1) {
    if (!schedule) return;
    const target = semesterAt(semesterIndex(source) + direction);
    if (!target) return;
    setBusy(courseCode);
    setError("");
    try {
      applyResponse(await moveCourse(schedule, courseCode, { year: source.year, term: source.term }, target));
    } catch (moveError) {
      setError(moveError instanceof Error ? moveError.message : "Move failed.");
    } finally {
      setBusy("");
    }
  }

  return (
    <div className="workspace">
      <header className="page-header">
        <div>
          <p className="eyebrow">AI schedule</p>
          <h1>Eight-Semester Plan</h1>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <StatusBadge tone={error ? "error" : validation?.valid ? "ok" : "neutral"}>
            {error || (validation ? `${validation.totalCredits} planned credits` : `${totalCredits} planned credits`)}
          </StatusBadge>
          <button type="button" className="secondary-button" onClick={() => void runValidate()} disabled={!schedule || !!busy}>
            <ShieldCheck size={17} aria-hidden="true" />
            Validate
          </button>
          <button type="button" className="primary-button" onClick={() => void runGenerate()} disabled={!!busy}>
            {busy === "generate" ? <RefreshCw size={17} className="animate-spin" /> : <Bot size={17} />}
            Generate
          </button>
        </div>
      </header>

      <section className="toolbar">
        <label className="field grow">
          <span>Generation note</span>
          <input value={note} onChange={(event) => setNote(event.target.value)} />
        </label>
      </section>

      <div className="content-grid plan-layout">
        <section className="semester-grid">
          {!schedule ? (
            <div className="empty-state">Loading schedule</div>
          ) : (
            schedule.semesters.map((semester) => (
              <article key={`${semester.year}-${semester.term}`} className="semester-column">
                <div className="semester-head">
                  <div>
                    <h2>
                      Y{semester.year} {termLabel(semester.term)}
                    </h2>
                    <p>{semester.totalCredits ?? 0} credits</p>
                  </div>
                  {semester.year === 3 && semester.term === "SPRING" && <StatusBadge tone="info">exchange</StatusBadge>}
                </div>

                <div className="course-stack">
                  {semester.courses.map((course) => {
                    const currentIndex = semesterIndex(semester);
                    return (
                      <div key={course.code} className="plan-course">
                        <div className="min-w-0">
                          <div className="font-bold">{course.code}</div>
                          <div className="truncate text-xs text-ink/60">{course.title}</div>
                        </div>
                        <div className="move-controls">
                          <button
                            type="button"
                            className="icon-button small"
                            onClick={() => void shiftCourse(course.code, semester, -1)}
                            disabled={currentIndex === 0 || busy === course.code}
                            title="Move earlier"
                            aria-label={`Move ${course.code} earlier`}
                          >
                            <ArrowLeft size={14} />
                          </button>
                          <button
                            type="button"
                            className="icon-button small"
                            onClick={() => void shiftCourse(course.code, semester, 1)}
                            disabled={currentIndex === 7 || busy === course.code}
                            title="Move later"
                            aria-label={`Move ${course.code} later`}
                          >
                            <ArrowRight size={14} />
                          </button>
                        </div>
                      </div>
                    );
                  })}
                  {!semester.courses.length && <div className="empty-slot">Open</div>}
                </div>
              </article>
            ))
          )}
        </section>

        <ProgressPanel progress={progress} validation={validation} />
      </div>
    </div>
  );
}
