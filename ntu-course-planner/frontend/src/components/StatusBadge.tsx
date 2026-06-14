import type { ReactNode } from "react";

type Tone = "ok" | "warn" | "error" | "info" | "neutral";

const toneClass: Record<Tone, string> = {
  ok: "border-ntu/25 bg-ntu/10 text-ntu",
  warn: "border-brass/25 bg-brass/10 text-brass",
  error: "border-vermilion/25 bg-vermilion/10 text-vermilion",
  info: "border-signal/25 bg-signal/10 text-signal",
  neutral: "border-line bg-panel text-ink/70"
};

export function StatusBadge({ children, tone = "neutral" }: { children: ReactNode; tone?: Tone }) {
  return (
    <span className={`inline-flex min-h-7 items-center rounded-md border px-2.5 text-xs font-semibold ${toneClass[tone]}`}>
      {children}
    </span>
  );
}
