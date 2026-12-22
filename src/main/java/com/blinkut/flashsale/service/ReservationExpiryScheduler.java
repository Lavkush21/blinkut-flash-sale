
package com.blinkut.flashsale.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationExpiryScheduler {

    private final InventoryReservationService reservationService;

    public ReservationExpiryScheduler(
            InventoryReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Scheduled(fixedDelay = 10000)
    public void processExpiredReservations() {

        System.out.println("Reservation Scheduler Running: "
                + java.time.LocalDateTime.now());

        reservationService.expireReservations();
    }
}
