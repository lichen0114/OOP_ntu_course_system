"use client";

import { getPreferences, updatePreferences } from "@/lib/api";
import type { Preference } from "@/lib/types";
import { Save, SlidersHorizontal } from "lucide-react";
import { useEffect, useState } from "react";
import { StatusBadge } from "./StatusBadge";

export function PreferencesForm() {
  const [preference, setPreference] = useState<Preference | null>(null);
  const [saving, setSaving] = useState(false);
  const [status, setStatus] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    getPreferences()
      .then(setPreference)
      .catch((loadError) => setError(loadError instanceof Error ? loadError.message : "Unable to load preferences."));
  }, []);

  async function save() {
    if (!preference) return;
    setSaving(true);
    setError("");
    setStatus("");
    try {
      setPreference(await updatePreferences(preference));
      setStatus("Saved");
    } catch (saveError) {
      setError(saveError instanceof Error ? saveError.message : "Save failed.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="workspace narrow">
      <header className="page-header">
        <div>
          <p className="eyebrow">Planner input</p>
          <h1>Preferences</h1>
        </div>
        <StatusBadge tone={error ? "error" : status ? "ok" : "neutral"}>{error || status || "student 1"}</StatusBadge>
      </header>

      {!preference ? (
        <div className="empty-state">Loading preferences</div>
      ) : (
        <section className="form-panel">
          <div className="panel-heading">
            <h2 className="flex items-center gap-2">
              <SlidersHorizontal size={18} aria-hidden="true" />
              Constraints
            </h2>
          </div>

          <div className="form-grid">
            <label className="field">
              <span>Preferred start</span>
              <input
                type="time"
                value={preference.preferredStartTime}
                onChange={(event) => setPreference({ ...preference, preferredStartTime: event.target.value })}
              />
            </label>
            <label className="field">
              <span>Preferred end</span>
              <input
                type="time"
                value={preference.preferredEndTime}
                onChange={(event) => setPreference({ ...preference, preferredEndTime: event.target.value })}
              />
            </label>
            <label className="field">
              <span>Max credits</span>
              <input
                type="number"
                min={1}
                max={30}
                value={preference.maxCreditsPerSemester}
                onChange={(event) =>
                  setPreference({ ...preference, maxCreditsPerSemester: Number(event.target.value) })
                }
              />
            </label>
            <label className="toggle-row">
              <input
                type="checkbox"
                checked={preference.avoidFriday}
                onChange={(event) => setPreference({ ...preference, avoidFriday: event.target.checked })}
              />
              <span>Avoid Friday classes</span>
            </label>
          </div>

          <div className="mt-6 flex justify-end">
            <button type="button" className="primary-button" onClick={() => void save()} disabled={saving}>
              <Save size={17} aria-hidden="true" />
              {saving ? "Saving" : "Save"}
            </button>
          </div>
        </section>
      )}
    </div>
  );
}
