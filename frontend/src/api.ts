import type {
  Charger,
  CreateReservationPayload,
  DailyEnergyMix,
  OptimalWindow,
  Reservation,
} from "./types";

async function checkResponse(response: Response): Promise<void> {
  if (response.ok) return;

  let message = `Request failed (${response.status})`;
  try {
    const errorBody = await response.json();
    if (errorBody?.message) {
      message = errorBody.message;
    }
  } catch {
    throw new Error(message);
  }
  throw new Error(message);
}

export const api = {
  async getChargers(): Promise<Charger[]> {
    const response = await fetch("/api/chargers");
    await checkResponse(response);
    return response.json();
  },

  async getEnergyMix(): Promise<DailyEnergyMix[]> {
    const response = await fetch("/api/energy/mix");
    await checkResponse(response);
    return response.json();
  },

  async getOptimalWindow(hours: number): Promise<OptimalWindow> {
    const response = await fetch(`/api/energy/optimal-window?hours=${hours}`);
    await checkResponse(response);
    return response.json();
  },

  async getReservations(): Promise<Reservation[]> {
    const response = await fetch("/api/reservations");
    await checkResponse(response);
    return response.json();
  },

  async createReservation(
    payload: CreateReservationPayload,
  ): Promise<Reservation> {
    const response = await fetch("/api/reservations", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    await checkResponse(response);
    return response.json();
  },

  async cancelReservation(id: string): Promise<void> {
    const response = await fetch(`/api/reservations/${id}`, {
      method: "DELETE",
    });
    await checkResponse(response);
  },
};
