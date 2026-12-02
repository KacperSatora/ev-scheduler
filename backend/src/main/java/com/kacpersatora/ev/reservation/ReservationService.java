package com.kacpersatora.ev.reservation;

import com.kacpersatora.ev.charger.Charger;
import com.kacpersatora.ev.charger.ChargerRepository;
import com.kacpersatora.ev.reservation.dto.CreateReservationRequest;
import com.kacpersatora.ev.reservation.dto.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ChargerRepository chargerRepository;

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservations() {
        return reservationRepository.findAllByOrderByStartTimeAsc().stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Instant startTime = request.startTime()
                .toInstant()
                .truncatedTo(ChronoUnit.MINUTES);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MINUTES);

        if (startTime.isBefore(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation cannot be made for past date");
        }

        Charger charger = chargerRepository.findById(request.chargerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Charger not found"));

        Instant endTime = startTime.plus(request.durationHours(), ChronoUnit.HOURS);

        if (reservationRepository.hasOverlappingReservation(charger.getId(), startTime, endTime)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This charger is already reserved"
            );
        }

        Reservation reservation = new Reservation(charger, startTime, endTime);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.from(saved);
    }

    @Transactional
    public void cancelReservation(UUID reservationId) {
        if (!reservationRepository.existsById(reservationId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found");
        }

        reservationRepository.deleteById(reservationId);
    }
}
