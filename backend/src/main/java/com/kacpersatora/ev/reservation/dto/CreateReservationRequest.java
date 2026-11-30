package com.kacpersatora.ev.reservation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateReservationRequest(
        @NotNull(message = "Charger ID is required")
        UUID chargerId,

        @NotNull(message = "Start time is required")
        OffsetDateTime startTime,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least 1h")
        @Max(value = 6, message = "Duration cannot be longer than 6h")
        Integer durationHours
) {
}
