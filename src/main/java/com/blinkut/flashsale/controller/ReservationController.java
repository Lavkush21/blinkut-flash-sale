
package com.blinkut.flashsale.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blinkut.flashsale.entity.InventoryReservation;
import com.blinkut.flashsale.service.InventoryReservationService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final InventoryReservationService reservationService;

    public ReservationController(
            InventoryReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // Create reservation
    @PostMapping
    public ResponseEntity<?> createReservation(
            @RequestParam Long storeId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {

        try {
            InventoryReservation reservation =
                    reservationService.createReservation(
                            storeId, productId, quantity);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(reservation);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Confirm reservation
    @PostMapping("/{reservationId}/confirm")
    public ResponseEntity<?> confirmReservation(
            @PathVariable Long reservationId) {

        try {
            reservationService.confirmReservation(reservationId);

            return ResponseEntity.ok(
                    "Reservation confirmed successfully");

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Release reservation
    @PostMapping("/{reservationId}/release")
    public ResponseEntity<?> releaseReservation(
            @PathVariable Long reservationId) {

        try {
            reservationService.releaseReservation(reservationId);

            return ResponseEntity.ok(
                    "Reservation released successfully");

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}
