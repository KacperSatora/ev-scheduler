import { useEffect, useState } from "react";
import { CalendarDays, List } from "lucide-react";
import { api } from "../../api";
import type {
  Charger,
  CreateReservationPayload,
  Reservation,
} from "../../types";
import { Card } from "../ui/Card";
import { StatusBanner } from "../ui/StatusBanner";
import { ReservationForm } from "./ReservationForm";
import { ReservationList } from "./ReservationList";
import { WeeklyCalendarView } from "./WeeklyCalendarView";

interface ReservationsSectionProps {
  startTimeInput: string;
  onStartTimeChange: (value: string) => void;
  durationHours: number;
  onDurationChange: (hours: number) => void;
}

export function ReservationsSection({
  startTimeInput,
  onStartTimeChange,
  durationHours,
  onDurationChange,
}: ReservationsSectionProps) {
  const [chargers, setChargers] = useState<Charger[]>([]);
  const [reservations, setReservations] = useState<Reservation[]>([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [cancelingId, setCancelingId] = useState<string | null>(null);
  const [view, setView] = useState<"list" | "calendar">("list");

  const [banner, setBanner] = useState<{
    variant: "error" | "success" | "info";
    message: string;
  } | null>(null);

  useEffect(() => {
    Promise.all([api.getChargers(), api.getReservations()])
      .then(([chargerData, reservationData]) => {
        setChargers(chargerData);
        setReservations(reservationData);
      })
      .catch((err: Error) =>
        setBanner({ variant: "error", message: err.message }),
      )
      .finally(() => setLoading(false));
  }, []);

  const handleCreate = async (payload: CreateReservationPayload) => {
    setSubmitting(true);
    setBanner(null);

    try {
      const created = await api.createReservation(payload);
      setReservations((prev) =>
        [...prev, created].sort((a, b) =>
          a.startTime.localeCompare(b.startTime),
        ),
      );
      setBanner({
        variant: "success",
        message: `Reserved ${created.chargerName} successfully.`,
      });
    } catch (err) {
      const message =
        err instanceof Error ? err.message : "Failed to create reservation";
      setBanner({ variant: "error", message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCancel = async (id: string) => {
    setCancelingId(id);
    setBanner(null);

    try {
      await api.cancelReservation(id);
      setReservations((prev) => prev.filter((item) => item.id !== id));
      setBanner({ variant: "info", message: "Reservation canceled." });
    } catch (err) {
      const message =
        err instanceof Error ? err.message : "Failed to cancel reservation";
      setBanner({ variant: "error", message });
    } finally {
      setCancelingId(null);
    }
  };

  return (
    <div className="grid gap-6 lg:grid-cols-12 items-start">
      <div className="lg:col-span-4">
        <Card title="Book a Charger" subtitle="Reserve 1–6 hour slots (UTC)">
          <ReservationForm
            chargers={chargers}
            startTimeInput={startTimeInput}
            onStartTimeChange={onStartTimeChange}
            durationHours={durationHours}
            onDurationChange={onDurationChange}
            submitting={submitting}
            onSubmit={handleCreate}
          />
        </Card>
      </div>

      <div className="lg:col-span-8">
        <Card
          title="Reservations"
          subtitle={`${reservations.length} scheduled`}
          action={
            <div className="inline-flex segmented-group">
              <button
                type="button"
                onClick={() => setView("list")}
                className={`px-3 py-1.5 text-xs font-medium inline-flex items-center gap-1.5 ${
                  view === "list" ? "segmented-btn-active" : "segmented-btn"
                }`}
              >
                <List className="w-3.5 h-3.5" />
                List
              </button>
              <button
                type="button"
                onClick={() => setView("calendar")}
                className={`px-3 py-1.5 text-xs font-medium inline-flex items-center gap-1.5 ${
                  view === "calendar" ? "segmented-btn-active" : "segmented-btn"
                }`}
              >
                <CalendarDays className="w-3.5 h-3.5" />
                Calendar
              </button>
            </div>
          }
        >
          <div className="space-y-4">
            {banner && (
              <StatusBanner variant={banner.variant} message={banner.message} />
            )}

            {loading ? (
              <p className="text-sm text-muted py-6">Loading reservations...</p>
            ) : view === "list" ? (
              <ReservationList
                reservations={reservations}
                cancelingId={cancelingId}
                onCancel={handleCancel}
              />
            ) : (
              <WeeklyCalendarView
                reservations={reservations}
                cancelingId={cancelingId}
                onCancel={handleCancel}
              />
            )}
          </div>
        </Card>
      </div>
    </div>
  );
}
