import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import type { DailyEnergyMix } from "../../types";
import {
  ALL_FUELS,
  FUEL_COLORS,
  formatDateHeading,
  formatFuelLabel,
} from "../../utils/formatters";

interface EnergyMixChartProps {
  days: DailyEnergyMix[];
}

export function EnergyMixChart({ days }: EnergyMixChartProps) {
  const chartData = days.map((day) => ({
    label: formatDateHeading(day.date),
    ...day.averageMix,
  }));

  const activeFuels = ALL_FUELS.filter((fuel) =>
    days.some((day) => (day.averageMix[fuel] ?? 0) > 0),
  );

  return (
    <div className="h-72 w-full">
      <ResponsiveContainer width="100%" height="100%">
        <BarChart
          data={chartData}
          margin={{ top: 8, right: 8, left: -16, bottom: 0 }}
        >
          <CartesianGrid
            strokeDasharray="2 2"
            stroke="#8d8d8d"
            strokeOpacity={0.25}
          />
          <XAxis
            dataKey="label"
            tick={{ fontSize: 12, fill: "currentColor" }}
            axisLine={{ stroke: "#8d8d8d" }}
            tickLine={false}
          />
          <YAxis
            unit="%"
            domain={[0, 100]}
            tick={{ fontSize: 12, fill: "currentColor" }}
            axisLine={false}
            tickLine={false}
          />
          <Tooltip
            formatter={(value, name) => [
              `${Number(value).toFixed(1)}%`,
              formatFuelLabel(String(name)),
            ]}
            contentStyle={{
              backgroundColor: "#171717",
              border: "1px solid #404040",
              borderRadius: "6px",
              color: "#f5f5f5",
              fontSize: "12px",
            }}
          />
          <Legend
            formatter={(value) => formatFuelLabel(String(value))}
            wrapperStyle={{ fontSize: "12px", paddingTop: "12px" }}
          />
          {activeFuels.map((fuel) => (
            <Bar
              key={fuel}
              dataKey={fuel}
              stackId="mix"
              fill={FUEL_COLORS[fuel] ?? "#8d8d8d"}
            />
          ))}
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
