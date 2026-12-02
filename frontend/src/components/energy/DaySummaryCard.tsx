import { Leaf } from "lucide-react";
import type { DailyEnergyMix } from "../../types";
import { formatDateHeading } from "../../utils/formatters";

interface DaySummaryCardProps {
  day: DailyEnergyMix;
  dayLabel: string;
  isCleanest: boolean;
}

export function DaySummaryCard({
  day,
  dayLabel,
  isCleanest,
}: DaySummaryCardProps) {
  const noData = Object.keys(day.averageMix).length === 0;

  return (
    <div
      className={`p-4 border rounded-md transition-colors ${
        isCleanest
          ? "bg-highlight border-brand border-2"
          : "bg-subtle border-line"
      }`}
    >
      <div className="flex items-center justify-between gap-2">
        <div>
          <p className="text-xs font-medium text-muted">{dayLabel}</p>
          <p className="text-sm font-semibold mt-0.5">
            {formatDateHeading(day.date)}
          </p>
        </div>

        {isCleanest && (
          <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded text-xs font-medium bg-brand text-white">
            <Leaf className="w-3 h-3" />
            Cleanest
          </span>
        )}
      </div>

      <div className="mt-4">
        {noData ? (
          <p className="text-sm text-muted">No forecast data</p>
        ) : (
          <>
            <p className="text-3xl font-bold text-brand-fg">
              {day.cleanEnergyPercentage.toFixed(1)}%
            </p>
            <p className="text-xs text-muted mt-1">Clean energy share</p>
          </>
        )}
      </div>
    </div>
  );
}
