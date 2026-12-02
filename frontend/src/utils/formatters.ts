export const CLEAN_FUELS = [
  "wind",
  "solar",
  "nuclear",
  "hydro",
  "biomass",
] as const;
export const OTHER_FUELS = ["gas", "imports", "coal", "other"] as const;
export const ALL_FUELS = [...CLEAN_FUELS, ...OTHER_FUELS] as const;

export const FUEL_COLORS: Record<string, string> = {
  wind: "#15803d",
  solar: "#22c55e",
  nuclear: "#0f766e",
  hydro: "#14b8a6",
  biomass: "#86efac",
  gas: "#8d8d8d",
  imports: "#a8a8a8",
  coal: "#525252",
  other: "#c6c6c6",
};

export function formatFuelLabel(fuel: string): string {
  return fuel.charAt(0).toUpperCase() + fuel.slice(1);
}

export function formatDateHeading(isoDate: string): string {
  const date = new Date(`${isoDate}T00:00:00Z`);
  return date.toLocaleDateString("en-GB", {
    weekday: "short",
    day: "2-digit",
    month: "short",
    timeZone: "UTC",
  });
}

export function formatUtcDateTime(isoString: string): string {
  const date = new Date(isoString);
  return (
    date.toLocaleString("en-GB", {
      day: "2-digit",
      month: "short",
      hour: "2-digit",
      minute: "2-digit",
      hour12: false,
      timeZone: "UTC",
    }) + " UTC"
  );
}

export function toUtcDateTimeInput(isoString: string): string {
  return new Date(isoString).toISOString().slice(0, 16);
}

export function getNextWholeHourUtcInput(): string {
  const next = new Date();
  next.setUTCMinutes(0, 0, 0);
  next.setUTCHours(next.getUTCHours() + 1);
  return next.toISOString().slice(0, 16);
}

export function formatUtcTime(isoString: string): string {
  return new Date(isoString).toLocaleTimeString("en-GB", {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
    timeZone: "UTC",
  });
}

export function toUtcDateKey(date: Date): string {
  return date.toISOString().slice(0, 10);
}

export function getTodayUtc(): Date {
  const now = new Date();
  return new Date(
    Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate()),
  );
}

export function getDaysFromUtc(startDate: Date, count = 7): Date[] {
  const result: Date[] = [];
  for (let i = 0; i < count; i++) {
    const day = new Date(startDate);
    day.setUTCDate(startDate.getUTCDate() + i);
    result.push(day);
  }
  return result;
}
