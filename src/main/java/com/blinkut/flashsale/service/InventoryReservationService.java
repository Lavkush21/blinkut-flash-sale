
package com.blinkut.flashsale.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.entity.InventoryReservation;
import com.blinkut.flashsale.entity.ReservationStatus;
import com.blinkut.flashsale.repository.InventoryReservationRepository;

@Service
public class InventoryReservationService {

    private final InventoryReservationRepository reservationRepository;
    private final InventoryService inventoryService;

    public InventoryReservationService(
            InventoryReservationRepository reservationRepository,
            InventoryService inventoryService) {

        this.reservationRepository = reservationRepository;
        this.inventoryService = inventoryService;
    }

    // Create Inventory Reservation
    @Transactional
    public InventoryReservation createReservation(
            Long storeId, Long productId, Integer quantity) {

        if (storeId == null || storeId <= 0
                || productId == null || productId <= 0
                || quantity == null || quantity <= 0) {

            throw new IllegalArgumentException(
                    "Invalid reservation details");
        }

        boolean reserved = inventoryService.reserveStock(
                storeId, productId, quantity);

        if (!reserved) {
            throw new IllegalArgumentException(
                    "Insufficient available stock");
        }

        LocalDateTime expiryTime =
                LocalDateTime.now().plusMinutes(5);

        InventoryReservation reservation =
                new InventoryReservation(
                        storeId, productId, quantity, expiryTime);

        return reservationRepository.save(reservation);
    }

    // Automatically Expire Reservations
    @Transactional
    public void expireReservations() {

        LocalDateTime now = LocalDateTime.now();

        List<InventoryReservation> expiredReservations =
                reservationRepository.findByStatusAndExpiresAtBefore(
                        ReservationStatus.RESERVED, now);

        for (InventoryReservation reservation : expiredReservations) {

            int updatedRows = reservationRepository.updateStatus(
                    reservation.getId(),
                    ReservationStatus.RESERVED,
                    ReservationStatus.EXPIRED);

            if (updatedRows == 1) {

                inventoryService.releaseStock(
                        reservation.getStoreId(),
                        reservation.getProductId(),
                        reservation.getQuantity());
            }
        }
    }

    // Confirm Reservation
    @Transactional
    public void confirmReservation(Long reservationId) {

        if (reservationId == null || reservationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid reservation ID");
        }

        int updatedRows = reservationRepository.confirmReservation(
                reservationId,
                ReservationStatus.RESERVED,
                ReservationStatus.CONFIRMED);

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Reservation not found, expired or already confirmed");
        }
    }

    // Release Reservation When Payment Fails
    @Transactional
    public void releaseReservation(Long reservationId) {

        if (reservationId == null || reservationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid reservation ID");
        }

        InventoryReservation reservation =
                reservationRepository.findById(reservationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Reservation not found"));

        int updatedRows = reservationRepository.updateStatus(
                reservationId,
                ReservationStatus.RESERVED,
                ReservationStatus.RELEASED);

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Reservation already processed or expired");
        }

        inventoryService.releaseStock(
                reservation.getStoreId(),
                reservation.getProductId(),
                reservation.getQuantity());
    }
}