import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import type { Reservation } from "../../types";
import {
  getDaysFromUtc,
  getTodayUtc,
  toUtcDateKey,
} from "../../utils/formatters";
import { WeeklyCalendarView } from "./WeeklyCalendarView";

describe("WeeklyCalendarView", () => {
  it("renders overnight reservations across both days and triggers cancellation", () => {
    const days = getDaysFromUtc(getTodayUtc(), 7);
    const day1Key = toUtcDateKey(days[0]);
    const day2Key = toUtcDateKey(days[1]);

    const overnightBooking: Reservation = {
      id: "res-1",
      chargerId: "c1",
      chargerName: "Charger 1",
      chargerLocation: "Waterloo",
      startTime: `${day1Key}T22:00:00Z`,
      endTime: `${day2Key}T02:00:00Z`,
    };

    const handleCancel = vi.fn();
    render(
      <WeeklyCalendarView
        reservations={[overnightBooking]}
        cancelingId={null}
        onCancel={handleCancel}
      />,
    );

    expect(screen.getByText("22:00–24:00")).toBeInTheDocument();
    expect(screen.getByText("00:00–02:00")).toBeInTheDocument();

    const cancelButtons = screen.getAllByRole("button", {
      name: /Cancel Charger 1 reservation/i,
    });
    expect(cancelButtons).toHaveLength(2);

    fireEvent.click(cancelButtons[0]);
    expect(handleCancel).toHaveBeenCalledWith("res-1");
  });
});
