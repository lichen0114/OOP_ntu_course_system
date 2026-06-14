import { StatusBadge } from "@/components/StatusBadge";
import { ArrowRight, BookOpen, CalendarDays, SlidersHorizontal } from "lucide-react";
import Link from "next/link";

const actions = [
  {
    href: "/courses",
    title: "Course Catalog",
    copy: "Search seeded NTU courses and curate the wishlist.",
    icon: BookOpen,
    badge: "seed catalog"
  },
  {
    href: "/preferences",
    title: "Preferences",
    copy: "Set credit cap, class window, and Friday avoidance.",
    icon: SlidersHorizontal,
    badge: "AI input"
  },
  {
    href: "/plan",
    title: "Plan Board",
    copy: "Generate, validate, and move courses across 8 semesters.",
    icon: CalendarDays,
    badge: "validator"
  }
];

export default function Home() {
  return (
    <div className="workspace">
      <header className="page-header">
        <div>
          <p className="eyebrow">NTU AI Course Planner MVP</p>
          <h1>Planning Workspace</h1>
        </div>
        <StatusBadge tone="info">mock student id 1</StatusBadge>
      </header>

      <section className="home-board">
        {actions.map((action) => {
          const Icon = action.icon;
          return (
            <Link key={action.href} href={action.href} className="home-action">
              <div className="flex items-start justify-between gap-4">
                <Icon size={22} aria-hidden="true" />
                <StatusBadge>{action.badge}</StatusBadge>
              </div>
              <div>
                <h2>{action.title}</h2>
                <p>{action.copy}</p>
              </div>
              <div className="home-action-footer">
                <span>Open</span>
                <ArrowRight size={16} aria-hidden="true" />
              </div>
            </Link>
          );
        })}
      </section>

      <section className="operation-strip">
        <div>
          <span>AI</span>
          Direct Gemini REST call
        </div>
        <div>
          <span>Rules</span>
          Java validation after generation
        </div>
        <div>
          <span>Data</span>
          PostgreSQL seed catalog
        </div>
      </section>
    </div>
  );
}
