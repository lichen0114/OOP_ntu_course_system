"use client";

import { addWishlistCourse, courseCategories, getWishlist, listCourses, removeWishlistCourse } from "@/lib/api";
import type { Course, CourseCategory } from "@/lib/types";
import { Ban, Check, Clock3, Minus, Plus, Search } from "lucide-react";
import { useCallback, useEffect, useMemo, useState } from "react";
import { StatusBadge } from "./StatusBadge";

function displayEnum(value: string | null) {
  return value ? value.replaceAll("_", " ").toLowerCase() : "";
}

export function CourseSearch() {
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState<CourseCategory | "">("");
  const [courses, setCourses] = useState<Course[]>([]);
  const [wishlist, setWishlist] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const wishlistCodes = useMemo(() => new Set(wishlist.map((course) => course.code)), [wishlist]);

  const load = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [catalog, wishlistCourses] = await Promise.all([listCourses(query, category), getWishlist()]);
      setCourses(catalog);
      setWishlist(wishlistCourses);
    } catch (loadError) {
      setError(loadError instanceof Error ? loadError.message : "Unable to load courses.");
    } finally {
      setLoading(false);
    }
  }, [category, query]);

  useEffect(() => {
    void load();
  }, [load]);

  async function toggleWishlist(course: Course) {
    setError("");
    try {
      const nextWishlist = wishlistCodes.has(course.code)
        ? await removeWishlistCourse(course.code)
        : await addWishlistCourse(course.code);
      setWishlist(nextWishlist);
    } catch (wishlistError) {
      setError(wishlistError instanceof Error ? wishlistError.message : "Wishlist update failed.");
    }
  }

  return (
    <div className="workspace">
      <header className="page-header">
        <div>
          <p className="eyebrow">Catalog</p>
          <h1>Course Search</h1>
        </div>
        <StatusBadge tone={error ? "error" : "info"}>{error || `${courses.length} courses loaded`}</StatusBadge>
      </header>

      <section className="toolbar">
        <label className="field grow">
          <span>Search</span>
          <div className="input-with-icon">
            <Search size={17} aria-hidden="true" />
            <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Code or title" />
          </div>
        </label>
        <label className="field w-full sm:w-52">
          <span>Category</span>
          <select value={category} onChange={(event) => setCategory(event.target.value as CourseCategory | "")}>
            {courseCategories.map((item) => (
              <option key={item.value || "all"} value={item.value}>
                {item.label}
              </option>
            ))}
          </select>
        </label>
      </section>

      <div className="content-grid">
        <section className="course-list">
          {loading ? (
            <div className="empty-state">Loading catalog</div>
          ) : (
            courses.map((course) => (
              <article key={course.code} className="course-card">
                <div className="flex min-w-0 items-start justify-between gap-3">
                  <div className="min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <h2>{course.code}</h2>
                      <StatusBadge tone={course.category === "REQUIRED" ? "info" : "neutral"}>
                        {displayEnum(course.category)}
                      </StatusBadge>
                      {course.blocked && <StatusBadge tone="error">blocked</StatusBadge>}
                    </div>
                    <p className="mt-1 font-semibold text-ink">{course.title}</p>
                  </div>
                  <button
                    type="button"
                    className={`icon-button ${wishlistCodes.has(course.code) ? "is-active" : ""}`}
                    onClick={() => void toggleWishlist(course)}
                    aria-label={wishlistCodes.has(course.code) ? `Remove ${course.code}` : `Add ${course.code}`}
                    title={wishlistCodes.has(course.code) ? "Remove from wishlist" : "Add to wishlist"}
                  >
                    {wishlistCodes.has(course.code) ? <Minus size={17} /> : <Plus size={17} />}
                  </button>
                </div>
                <p className="mt-3 text-sm leading-6 text-ink/70">{course.description}</p>
                <div className="mt-4 flex flex-wrap gap-2 text-xs text-ink/65">
                  <span className="pill">{course.credits} credits</span>
                  <span className="pill">{course.semesterOffered.toLowerCase()}</span>
                  {course.generalEducationDimension && <span className="pill">{displayEnum(course.generalEducationDimension)}</span>}
                  {course.prerequisiteCodes.length > 0 && <span className="pill">pre {course.prerequisiteCodes.join(", ")}</span>}
                  {course.timeSlots.map((slot) => (
                    <span className="pill" key={`${course.code}-${slot.dayOfWeek}-${slot.startTime}`}>
                      <Clock3 size={13} aria-hidden="true" />
                      {slot.dayOfWeek.slice(0, 3)} {slot.startTime}-{slot.endTime}
                    </span>
                  ))}
                </div>
                {course.blocked && (
                  <div className="mt-3 flex items-center gap-2 rounded-md border border-vermilion/20 bg-vermilion/10 px-3 py-2 text-xs text-vermilion">
                    <Ban size={14} aria-hidden="true" />
                    {course.blockingReason}
                  </div>
                )}
              </article>
            ))
          )}
        </section>

        <aside className="side-panel">
          <div className="panel-heading">
            <h2>Wishlist</h2>
            <StatusBadge tone="ok">{wishlist.length}</StatusBadge>
          </div>
          <div className="mt-4 flex flex-col gap-2">
            {wishlist.map((course) => (
              <div key={course.code} className="row-item">
                <div>
                  <div className="font-bold">{course.code}</div>
                  <div className="text-xs text-ink/60">{course.title}</div>
                </div>
                <Check size={16} className="text-ntu" aria-hidden="true" />
              </div>
            ))}
            {!wishlist.length && <div className="empty-state compact">No wishlist courses</div>}
          </div>
        </aside>
      </div>
    </div>
  );
}
