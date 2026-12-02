import { CalendarPlus, MapPin, Trash2 } from "lucide-react";
import type { Reservation } from "../../types";
import { formatUtcDateTime } from "../../utils/formatters";
import { downloadReservationIcs } from "../../utils/icsExport";

interface ReservationListProps {
  reservations: Reservation[];
  cancelingId: string | null;
  onCancel: (id: string) => void;
}

function getDurationHours(startIso: string, endIso: string): number {
  const diffMs = new Date(endIso).getTime() - new Date(startIso).getTime();
  return Math.round(diffMs / (1000 * 60 * 60));
}

export function ReservationList({
  reservations,
  cancelingId,
  onCancel,
}: ReservationListProps) {
  if (reservations.length === 0) {
    return (
      <div className="py-10 text-center rounded-md border border-dashed border-line">
        <p className="text-sm text-muted">No reservations yet.</p>
        <p className="text-xs text-muted mt-1">
          Pick an optimal window above or book a slot on the left.
        </p>
      </div>
    );
  }

  return (
    <ul className="divide-y divide-line border border-line rounded-md overflow-hidden">
      {reservations.map((reservation) => {
        const hours = getDurationHours(
          reservation.startTime,
          reservation.endTime,
        );
        const isCanceling = cancelingId === reservation.id;

        return (
          <li
            key={reservation.id}
            className="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3 bg-subtle"
          >
            <div className="space-y-1 min-w-0">
              <div className="flex flex-wrap items-center gap-2">
                <span className="font-semibold text-sm">
                  {reservation.chargerName}
                </span>
                <span className="px-1.5 py-0.5 rounded text-xs font-medium bg-green-100 text-green-900 dark:bg-green-950 dark:text-green-200">
                  {hours}h
                </span>
              </div>

              <p className="text-xs text-muted flex items-center gap-1">
                <MapPin className="w-3.5 h-3.5 shrink-0" />
                <span className="truncate">{reservation.chargerLocation}</span>
              </p>

              <p className="text-xs pt-0.5">
                {formatUtcDateTime(reservation.startTime)} →{" "}
                {formatUtcDateTime(reservation.endTime)}
              </p>
            </div>

            <div className="flex items-center gap-2 shrink-0">
              <button
                type="button"
                onClick={() => downloadReservationIcs(reservation)}
                title="Download .ics calendar event"
                className="btn-outline"
              >
                <CalendarPlus className="w-3.5 h-3.5" />
                .ics
              </button>

              <button
                type="button"
                onClick={() => onCancel(reservation.id)}
                disabled={isCanceling}
                className="btn-danger"
              >
                <Trash2 className="w-3.5 h-3.5" />
                {isCanceling ? "Canceling..." : "Cancel"}
              </button>
            </div>
          </li>
        );
      })}
    </ul>
  );
}
