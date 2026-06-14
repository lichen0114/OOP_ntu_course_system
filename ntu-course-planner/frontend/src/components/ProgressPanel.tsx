import type { GraduationProgress, ValidationResult } from "@/lib/types";
import { AlertTriangle, CheckCircle2, GraduationCap } from "lucide-react";
import { StatusBadge } from "./StatusBadge";

function formatEnum(value: string) {
  return value.replaceAll("_", " ").toLowerCase();
}

export function ProgressPanel({
  progress,
  validation
}: {
  progress: GraduationProgress | null;
  validation: ValidationResult | null;
}) {
  return (
    <aside className="side-panel">
      <div className="panel-heading">
        <h2 className="flex items-center gap-2">
          <GraduationCap size={18} aria-hidden="true" />
          Progress
        </h2>
        {validation && <StatusBadge tone={validation.valid ? "ok" : "error"}>{validation.valid ? "valid" : "blocked"}</StatusBadge>}
      </div>

      {progress && (
        <div className="mt-4 grid grid-cols-2 gap-2">
          <div className="metric">
            <span>Completed</span>
            <strong>{progress.completedCredits}</strong>
          </div>
          <div className="metric">
            <span>Wishlist</span>
            <strong>{progress.wishlistCredits}</strong>
          </div>
          <div className="metric col-span-2">
            <span>Required</span>
            <strong>
              {progress.completedRequiredCourseCount}/{progress.requiredCourseCount}
            </strong>
          </div>
        </div>
      )}

      {validation && (
        <div className="mt-5 flex flex-col gap-3">
          <section>
            <h3 className="mini-heading">
              <AlertTriangle size={15} aria-hidden="true" />
              Errors
            </h3>
            <MessageList messages={validation.errors} empty="No hard validation errors" tone="error" />
          </section>
          <section>
            <h3 className="mini-heading">
              <CheckCircle2 size={15} aria-hidden="true" />
              Warnings
            </h3>
            <MessageList messages={validation.warnings} empty="No warnings" tone="warn" />
          </section>
          <section>
            <h3 className="mini-heading">Missing GE</h3>
            <div className="flex flex-wrap gap-2">
              {validation.missingGeneralEducationDimensions.length ? (
                validation.missingGeneralEducationDimensions.map((dimension) => (
                  <StatusBadge key={dimension} tone="warn">
                    {formatEnum(dimension)}
                  </StatusBadge>
                ))
              ) : (
                <StatusBadge tone="ok">complete</StatusBadge>
              )}
            </div>
          </section>
        </div>
      )}
    </aside>
  );
}

function MessageList({ messages, empty, tone }: { messages: string[]; empty: string; tone: "error" | "warn" }) {
  if (!messages.length) {
    return <p className="mt-2 text-xs text-ink/55">{empty}</p>;
  }
  return (
    <ul className="mt-2 flex flex-col gap-2">
      {messages.map((message) => (
        <li key={message} className={`message ${tone}`}>
          {message}
        </li>
      ))}
    </ul>
  );
}
