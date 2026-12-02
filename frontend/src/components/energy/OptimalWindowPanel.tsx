import { useEffect, useState } from "react";
import { ArrowRight, Clock, Sparkles } from "lucide-react";
import { api } from "../../api";
import type { OptimalWindow } from "../../types";
import { formatUtcDateTime } from "../../utils/formatters";
import { Card } from "../ui/Card";
import { DurationSelector } from "../ui/DurationSelector";
import { StatusBanner } from "../ui/StatusBanner";

interface OptimalWindowPanelProps {
  onScheduleWindow: (startTime: string, durationHours: number) => void;
}

export function OptimalWindowPanel({
  onScheduleWindow,
}: OptimalWindowPanelProps) {
  const [hours, setHours] = useState<number>(3);
  const [result, setResult] = useState<OptimalWindow | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let ignore = false;

    api
      .getOptimalWindow(hours)
      .then((data) => {
        if (!ignore) setResult(data);
      })
      .catch((err: Error) => {
        if (!ignore) {
          setResult(null);
          setError(err.message);
        }
      })
      .finally(() => {
        if (!ignore) setLoading(false);
      });

    return () => {
      ignore = true;
    };
  }, [hours]);

  const handleHoursChange = (nextHours: number) => {
    if (nextHours === hours) return;
    setHours(nextHours);
    setLoading(true);
    setError(null);
  };

  return (
    <Card
      title="Best Charging Window"
      subtitle="Cleanest continuous charging slot over the next 2 days"
    >
      <div className="space-y-5">
        <DurationSelector value={hours} onChange={handleHoursChange} />

        {error && <StatusBanner variant="error" message={error} />}

        {loading && !error && (
          <p className="text-sm text-muted py-4">
            Calculating optimal {hours}h window...
          </p>
        )}

        {!loading && result && (
          <div className="p-4 bg-subtle rounded-md border border-line border-l-4 border-l-brand space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div className="space-y-1">
                <div className="flex items-center gap-1.5 text-xs font-medium text-muted">
                  <Clock className="w-3.5 h-3.5" />
                  Recommended Slot
                </div>
                <div className="flex flex-wrap items-center gap-2 text-sm sm:text-base font-semibold">
                  <span>{formatUtcDateTime(result.startTime)}</span>
                  <ArrowRight className="w-4 h-4 text-muted" />
                  <span>{formatUtcDateTime(result.endTime)}</span>
                </div>
              </div>

              <div className="sm:text-right">
                <div className="flex items-center sm:justify-end gap-1 text-xs font-medium text-muted">
                  <Sparkles className="w-3.5 h-3.5 text-brand-fg" />
                  Clean Energy
                </div>
                <p className="text-3xl font-bold text-brand-fg">
                  {result.cleanEnergyPercentage.toFixed(1)}%
                </p>
              </div>
            </div>

            <div className="pt-3 border-t border-line flex justify-end">
              <button
                type="button"
                onClick={() => onScheduleWindow(result.startTime, hours)}
                className="btn-primary"
              >
                Use This Window for Booking
              </button>
            </div>
          </div>
        )}
      </div>
    </Card>
  );
}
