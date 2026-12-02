import { fireEvent, render, screen } from "@testing-library/react";
import { useState } from "react";
import { describe, expect, it, vi } from "vitest";
import type { Charger, CreateReservationPayload } from "../../types";
import { ReservationForm } from "./ReservationForm";

const MOCK_CHARGERS: Charger[] = [
  { id: "c1", name: "Charger 1", location: "King's Cross", chargerPower: 200 },
  { id: "c2", name: "Charger 2", location: "Waterloo", chargerPower: 250 },
];

function FormHarness({
  onSubmit,
}: {
  onSubmit: (payload: CreateReservationPayload) => Promise<void>;
}) {
  const [startTimeInput, setStartTimeInput] = useState("2026-12-02T14:00");
  const [durationHours, setDurationHours] = useState(2);

  return (
    <ReservationForm
      chargers={MOCK_CHARGERS}
      startTimeInput={startTimeInput}
      onStartTimeChange={setStartTimeInput}
      durationHours={durationHours}
      onDurationChange={setDurationHours}
      submitting={false}
      onSubmit={onSubmit}
    />
  );
}

describe("ReservationForm", () => {
  it("defaults to the first charger and submits selected charger, UTC start time, and duration", () => {
    const handleSubmit = vi.fn().mockResolvedValue(undefined);
    render(<FormHarness onSubmit={handleSubmit} />);

    const select = screen.getByLabelText("Charger") as HTMLSelectElement;
    expect(select.value).toBe("c1");

    fireEvent.change(select, { target: { value: "c2" } });
    fireEvent.click(screen.getByRole("button", { name: "4h" }));
    fireEvent.click(screen.getByRole("button", { name: /Book Charger/i }));

    expect(handleSubmit).toHaveBeenCalledWith({
      chargerId: "c2",
      startTime: "2026-12-02T14:00Z",
      durationHours: 4,
    });
  });
});
