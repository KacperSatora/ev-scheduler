import type { Reservation } from "../types";

function toIcsTimestamp(isoString: string): string {
  return new Date(isoString)
    .toISOString()
    .replace(/[-:]/g, "")
    .replace(/\.\d{3}Z$/, "Z");
}

export function downloadReservationIcs(reservation: Reservation): void {
  const lines = [
    "BEGIN:VCALENDAR",
    "VERSION:2.0",
    "PRODID:-//GridCharge UK//EV Scheduler//EN",
    "BEGIN:VEVENT",
    `UID:${reservation.id}@gridcharge-uk`,
    `DTSTAMP:${toIcsTimestamp(new Date().toISOString())}`,
    `DTSTART:${toIcsTimestamp(reservation.startTime)}`,
    `DTEND:${toIcsTimestamp(reservation.endTime)}`,
    `SUMMARY:EV Charging — ${reservation.chargerName}`,
    `LOCATION:${reservation.chargerLocation}`,
    "DESCRIPTION:Scheduled via GridCharge UK smart charging portal.",
    "END:VEVENT",
    "END:VCALENDAR",
  ];

  const blob = new Blob([lines.join("\r\n")], {
    type: "text/calendar;charset=utf-8",
  });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = `ev-charge-${reservation.startTime.slice(0, 10)}.ics`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}
