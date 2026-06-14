"use client";

import { BookOpen, CalendarDays, Gauge, SlidersHorizontal } from "lucide-react";
import type { LucideIcon } from "lucide-react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import type { ReactNode } from "react";

const navItems: Array<{ href: string; label: string; icon: LucideIcon }> = [
  { href: "/", label: "Workspace", icon: Gauge },
  { href: "/courses", label: "Courses", icon: BookOpen },
  { href: "/preferences", label: "Preferences", icon: SlidersHorizontal },
  { href: "/plan", label: "Plan", icon: CalendarDays }
];

export function AppShell({ children }: { children: ReactNode }) {
  const pathname = usePathname();

  return (
    <div className="min-h-screen bg-paper text-ink">
      <div className="shell-grid">
        <aside className="border-r border-line bg-panel">
          <div className="sticky top-0 flex h-screen flex-col gap-6 px-4 py-5">
            <Link href="/" className="block rounded-md border border-ink/10 bg-ink px-3 py-3 text-panel shadow-rule">
              <div className="text-sm font-bold">NTU Planner</div>
              <div className="mt-1 text-xs text-panel/70">student 1 · IM</div>
            </Link>
            <nav className="flex flex-col gap-1">
              {navItems.map((item) => {
                const active = item.href === "/" ? pathname === item.href : pathname.startsWith(item.href);
                const Icon = item.icon;
                return (
                  <Link
                    key={item.href}
                    href={item.href}
                    className={`flex items-center gap-2 rounded-md px-3 py-2 text-sm font-semibold transition ${
                      active ? "bg-ntu text-white" : "text-ink/70 hover:bg-ink/5 hover:text-ink"
                    }`}
                  >
                    <Icon aria-hidden="true" size={17} strokeWidth={2.2} />
                    <span>{item.label}</span>
                  </Link>
                );
              })}
            </nav>
            <div className="mt-auto rounded-md border border-line bg-paper p-3 text-xs leading-5 text-ink/65">
              Backend: <span className="font-semibold text-ink">localhost:8080</span>
              <br />
              API namespace: <span className="font-semibold text-ink">/api</span>
            </div>
          </div>
        </aside>
        <main className="min-w-0">{children}</main>
      </div>
    </div>
  );
}
