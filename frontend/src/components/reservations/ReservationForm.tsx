import { useState } from "react";
import type { FormEvent } from "react";
import { PlugZap } from "lucide-react";
import type { Charger, CreateReservationPayload } from "../../types";
import { DurationSelector } from "../ui/DurationSelector";

interface ReservationFormProps {
  chargers: Charger[];
  startTimeInput: string;
  onStartTimeChange: (value: string) => void;
  durationHours: number;
  onDurationChange: (hours: number) => void;
  submitting: boolean;
  onSubmit: (payload: CreateReservationPayload) => Promise<void>;
}

export function ReservationForm({
  chargers,
  startTimeInput,
  onStartTimeChange,
  durationHours,
  onDurationChange,
  submitting,
  onSubmit,
}: ReservationFormProps) {
  const [chargerId, setChargerId] = useState("");
  const activeChargerId = chargerId || chargers[0]?.id || "";
  const selectedCharger = chargers.find((c) => c.id === activeChargerId);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    if (!activeChargerId || !startTimeInput) return;

    await onSubmit({
      chargerId: activeChargerId,
      startTime: `${startTimeInput}Z`,
      durationHours,
    });
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-5">
      <div>
        <label htmlFor="charger-select" className="field-label">
          Charger
        </label>
        <select
          id="charger-select"
          value={activeChargerId}
          onChange={(e) => setChargerId(e.target.value)}
          disabled={chargers.length === 0}
          className="field-input"
        >
          {chargers.map((charger) => (
            <option key={charger.id} value={charger.id}>
              {charger.name} — {charger.chargerPower} kW
            </option>
          ))}
        </select>
        {selectedCharger && (
          <p className="text-xs text-muted mt-1.5">
            {selectedCharger.location} · {selectedCharger.chargerPower} kW
          </p>
        )}
      </div>

      <div>
        <label htmlFor="start-time" className="field-label">
          Start Time (UTC)
        </label>
        <input
          id="start-time"
          type="datetime-local"
          required
          value={startTimeInput}
          onChange={(e) => onStartTimeChange(e.target.value)}
          className="field-input"
        />
      </div>

      <DurationSelector value={durationHours} onChange={onDurationChange} />

      <button
        type="submit"
        disabled={submitting || !activeChargerId}
        className="btn-primary w-full h-10"
      >
        <PlugZap className="w-4 h-4" />
        {submitting ? "Booking..." : "Book Charger"}
      </button>
    </form>
  );
}
