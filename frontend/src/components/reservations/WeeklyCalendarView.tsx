import { useState } from "react";
import { ChevronLeft, ChevronRight, X } from "lucide-react";
import type { Reservation } from "../../types";
import {
  formatDateHeading,
  formatUtcTime,
  getDaysFromUtc,
  getTodayUtc,
  toUtcDateKey,
} from "../../utils/formatters";

const DAY_MS = 24 * 60 * 60 * 1000;

interface WeeklyCalendarViewProps {
  reservations: Reservation[];
  cancelingId: string | null;
  onCancel: (id: string) => void;
}

export function WeeklyCalendarView({
  reservations,
  cancelingId,
  onCancel,
}: WeeklyCalendarViewProps) {
  const [startDate, setStartDate] = useState<Date>(() => getTodayUtc());
  const [todayKey] = useState<string>(() => toUtcDateKey(getTodayUtc()));

  const days = getDaysFromUtc(startDate, 7);

  const shiftDays = (offsetDays: number) => {
    setStartDate((prev) => {
      const next = new Date(prev);
      next.setUTCDate(prev.getUTCDate() + offsetDays);
      return next;
    });
  };

  const rangeLabel = `${formatDateHeading(toUtcDateKey(days[0]))} – ${formatDateHeading(
    toUtcDateKey(days[6]),
  )} (UTC)`;

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <p className="text-xs font-medium text-muted">{rangeLabel}</p>

        <div className="inline-flex segmented-group">
          <button
            type="button"
            onClick={() => shiftDays(-7)}
            aria-label="Previous 7 days"
            className="p-1.5 segmented-btn"
          >
            <ChevronLeft className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => setStartDate(getTodayUtc())}
            className="px-2.5 text-xs font-medium segmented-btn"
          >
            Today
          </button>
          <button
            type="button"
            onClick={() => shiftDays(7)}
            aria-label="Next 7 days"
            className="p-1.5 segmented-btn"
          >
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-7 gap-2">
        {days.map((day) => {
          const key = toUtcDateKey(day);
          const isToday = key === todayKey;
          const dayStartMs = day.getTime();
          const dayEndMs = dayStartMs + DAY_MS;

          const dayBookings = reservations.filter((booking) => {
            const startMs = new Date(booking.startTime).getTime();
            const endMs = new Date(booking.endTime).getTime();
            return startMs < dayEndMs && endMs > dayStartMs;
          });

          return (
            <div
              key={key}
              className={`min-h-32 p-2.5 rounded-md border flex flex-col gap-2 ${
                isToday
                  ? "border-brand border-2 bg-highlight"
                  : "border-line bg-subtle"
              }`}
            >
              <div className="flex items-center justify-between border-b border-line pb-1.5">
                <span className="text-xs font-semibold">
                  {formatDateHeading(key)}
                </span>
                {isToday && (
                  <span className="text-[10px] font-semibold text-brand-fg">
                    Today
                  </span>
                )}
              </div>

              {dayBookings.length === 0 ? (
                <p className="text-xs text-muted my-auto">Free</p>
              ) : (
                <div className="space-y-1.5">
                  {dayBookings.map((booking) => {
                    const startMs = new Date(booking.startTime).getTime();
                    const endMs = new Date(booking.endTime).getTime();
                    const startLabel =
                      startMs < dayStartMs
                        ? "00:00"
                        : formatUtcTime(booking.startTime);
                    const endLabel =
                      endMs >= dayEndMs
                        ? "24:00"
                        : formatUtcTime(booking.endTime);

                    return (
                      <div
                        key={booking.id}
                        className="p-2 rounded bg-surface border border-line border-l-2 border-l-brand text-xs space-y-0.5"
                      >
                        <div className="flex items-start justify-between gap-1">
                          <span className="font-semibold text-[11px]">
                            {startLabel}–{endLabel}
                          </span>
                          <button
                            type="button"
                            onClick={() => onCancel(booking.id)}
                            disabled={cancelingId === booking.id}
                            aria-label={`Cancel ${booking.chargerName} reservation`}
                            className="text-muted hover:text-red-600 disabled:opacity-40 cursor-pointer"
                          >
                            <X className="w-3.5 h-3.5" />
                          </button>
                        </div>
                        <p className="text-[11px] text-muted truncate">
                          {booking.chargerName}
                        </p>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
