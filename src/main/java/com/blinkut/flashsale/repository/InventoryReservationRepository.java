
package com.blinkut.flashsale.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.blinkut.flashsale.entity.InventoryReservation;
import com.blinkut.flashsale.entity.ReservationStatus;

public interface InventoryReservationRepository
        extends JpaRepository<InventoryReservation, Long> {

    // Find expired reservations
    List<InventoryReservation> findByStatusAndExpiresAtBefore(
            ReservationStatus status,
            LocalDateTime currentTime
    );

    // Update reservation status safely
    @Modifying
    @Query("UPDATE InventoryReservation r SET r.status = :newStatus "
            + "WHERE r.id = :id AND r.status = :oldStatus")
    int updateStatus(
            @Param("id") Long id,
            @Param("oldStatus") ReservationStatus oldStatus,
            @Param("newStatus") ReservationStatus newStatus
    );

    // Confirm reservation
    @Modifying
    @Query("UPDATE InventoryReservation r SET r.status = :newStatus "
            + "WHERE r.id = :id AND r.status = :oldStatus")
    int confirmReservation(
            @Param("id") Long id,
            @Param("oldStatus") ReservationStatus oldStatus,
            @Param("newStatus") ReservationStatus newStatus
    );
}
