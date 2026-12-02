package com.kacpersatora.ev.reservation.dto;

import com.kacpersatora.ev.reservation.Reservation;

import java.time.Instant;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        UUID chargerId,
        String chargerName,
        String chargerLocation,
        Instant startTime,
        Instant endTime
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getCharger().getId(),
                reservation.getCharger().getName(),
                reservation.getCharger().getLocation(),
                reservation.getStartTime(),
                reservation.getEndTime()
        );
    }
}
