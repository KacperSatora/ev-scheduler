import { describe, expect, it } from "vitest";
import {
  formatFuelLabel,
  getDaysFromUtc,
  toUtcDateKey,
  toUtcDateTimeInput,
} from "./formatters";

describe("formatters", () => {
  it("capitalizes fuel labels", () => {
    expect(formatFuelLabel("wind")).toBe("Wind");
    expect(formatFuelLabel("biomass")).toBe("Biomass");
  });

  it("converts ISO UTC strings into datetime-local input format", () => {
    expect(toUtcDateTimeInput("2026-12-01T23:30:00Z")).toBe("2026-12-01T23:30");
  });

  it("builds consecutive UTC days starting from a given date", () => {
    const start = new Date("2026-11-29T00:00:00Z");
    const days = getDaysFromUtc(start, 7);

    expect(days).toHaveLength(7);
    expect(toUtcDateKey(days[0])).toBe("2026-11-29");
    expect(toUtcDateKey(days[2])).toBe("2026-12-01");
    expect(toUtcDateKey(days[6])).toBe("2026-12-05");
  });
});
