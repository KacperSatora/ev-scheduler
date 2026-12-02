export interface Charger {
  id: string;
  name: string;
  location: string;
  chargerPower: number;
}

export interface DailyEnergyMix {
  date: string;
  averageMix: Record<string, number>;
  cleanEnergyPercentage: number;
}

export interface OptimalWindow {
  startTime: string;
  endTime: string;
  cleanEnergyPercentage: number;
}

export interface Reservation {
  id: string;
  chargerId: string;
  chargerName: string;
  chargerLocation: string;
  startTime: string;
  endTime: string;
}

export interface CreateReservationPayload {
  chargerId: string;
  startTime: string;
  durationHours: number;
}
