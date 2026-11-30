package com.kacpersatora.ev.reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    List<Reservation> findAllByOrderByStartTimeAsc();

    @Query("""
                SELECT COUNT(r) > 0 FROM Reservation r
                WHERE r.charger.id = :chargerId
                   AND r.startTime < :endTime
                   AND r.endTime > :startTime
            """)
    boolean hasOverlappingReservation(
            @Param("chargerId") UUID chargerId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );
}
