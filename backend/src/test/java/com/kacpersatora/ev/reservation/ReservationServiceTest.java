package com.kacpersatora.ev.reservation;

import com.kacpersatora.ev.charger.Charger;
import com.kacpersatora.ev.charger.ChargerRepository;
import com.kacpersatora.ev.reservation.dto.CreateReservationRequest;
import com.kacpersatora.ev.reservation.dto.ReservationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ChargerRepository chargerRepository;

    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(reservationRepository, chargerRepository);
    }

    @Test
    void shouldCreateReservationAndTruncateSeconds() {
        UUID chargerId = UUID.randomUUID();
        Charger charger = new Charger("Bay A1", "London Hub", 150);
        charger.setId(chargerId);

        // Future timestamp with seconds (:45) to verify truncation to whole minutes
        OffsetDateTime startWithSeconds = OffsetDateTime.now(ZoneOffset.UTC)
                .plusDays(1)
                .withSecond(45)
                .withNano(0);
        Instant expectedStart = startWithSeconds.toInstant().truncatedTo(ChronoUnit.MINUTES);
        Instant expectedEnd = expectedStart.plus(3, ChronoUnit.HOURS);

        when(chargerRepository.findById(chargerId)).thenReturn(Optional.of(charger));
        when(reservationRepository.hasOverlappingReservation(chargerId, expectedStart, expectedEnd))
                .thenReturn(false);
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response = reservationService.createReservation(
                new CreateReservationRequest(chargerId, startWithSeconds, 3)
        );

        assertThat(response.chargerName()).isEqualTo("Bay A1");
        assertThat(response.startTime()).isEqualTo(expectedStart);
        assertThat(response.endTime()).isEqualTo(expectedEnd);
    }

    @Test
    void shouldRejectReservationInThePast() {
        OffsetDateTime pastTime = OffsetDateTime.now(ZoneOffset.UTC).minusHours(1);
        CreateReservationRequest request = new CreateReservationRequest(UUID.randomUUID(), pastTime, 2);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldRejectOverlappingReservationWithConflict() {
        UUID chargerId = UUID.randomUUID();
        Charger charger = new Charger("Bay A1", "London Hub", 150);
        charger.setId(chargerId);

        OffsetDateTime futureStart = OffsetDateTime.now(ZoneOffset.UTC).plusDays(1);

        when(chargerRepository.findById(chargerId)).thenReturn(Optional.of(charger));
        when(reservationRepository.hasOverlappingReservation(eq(chargerId), any(), any()))
                .thenReturn(true);

        CreateReservationRequest request = new CreateReservationRequest(chargerId, futureStart, 2);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void shouldDeleteExistingReservation() {
        UUID reservationId = UUID.randomUUID();
        when(reservationRepository.existsById(reservationId)).thenReturn(true);

        reservationService.cancelReservation(reservationId);

        verify(reservationRepository).deleteById(reservationId);
    }

    @Test
    void shouldThrowNotFoundWhenCancelingMissingReservation() {
        UUID reservationId = UUID.randomUUID();
        when(reservationRepository.existsById(reservationId)).thenReturn(false);

        assertThatThrownBy(() -> reservationService.cancelReservation(reservationId))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}