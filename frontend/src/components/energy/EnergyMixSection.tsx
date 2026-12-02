import { useEffect, useState } from "react";
import { RefreshCw } from "lucide-react";
import { api } from "../../api";
import type { DailyEnergyMix } from "../../types";
import { Card } from "../ui/Card";
import { StatusBanner } from "../ui/StatusBanner";
import { DaySummaryCard } from "./DaySummaryCard";
import { EnergyMixChart } from "./EnergyMixChart";

const DAY_LABELS = ["Today", "Tomorrow", "Day After Tomorrow"];

export function EnergyMixSection() {
  const [days, setDays] = useState<DailyEnergyMix[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .getEnergyMix()
      .then((data) => setDays(data))
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  const handleRefresh = () => {
    setLoading(true);
    setError(null);
    api
      .getEnergyMix()
      .then((data) => setDays(data))
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false));
  };

  let cleanestDate: string | null = null;
  let highestCleanShare = -1;
  for (const day of days) {
    const hasData = Object.keys(day.averageMix).length > 0;
    if (hasData && day.cleanEnergyPercentage > highestCleanShare) {
      highestCleanShare = day.cleanEnergyPercentage;
      cleanestDate = day.date;
    }
  }

  return (
    <Card
      title="UK Energy Mix"
      subtitle="3-day clean energy forecast (biomass, nuclear, hydro, wind, solar)"
      action={
        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading}
          className="btn-outline"
        >
          <RefreshCw
            className={`w-3.5 h-3.5 ${loading ? "animate-spin" : ""}`}
          />
          Refresh
        </button>
      }
    >
      {error && <StatusBanner variant="error" message={error} />}

      {loading && !error && (
        <p className="text-sm text-muted py-8">Loading energy mix...</p>
      )}

      {!loading && !error && days.length > 0 && (
        <div className="space-y-6">
          <div className="grid gap-4 md:grid-cols-3">
            {days.map((day, index) => (
              <DaySummaryCard
                key={day.date}
                day={day}
                dayLabel={DAY_LABELS[index] ?? `Day ${index + 1}`}
                isCleanest={day.date === cleanestDate}
              />
            ))}
          </div>

          <div className="pt-2">
            <h3 className="field-label mb-3">
              Average Fuel Breakdown by Day (%)
            </h3>
            <EnergyMixChart days={days} />
          </div>
        </div>
      )}
    </Card>
  );
}
