
package com.blinkut.flashsale.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blinkut.flashsale.entity.Order;
import com.blinkut.flashsale.entity.InventoryReservation;
import com.blinkut.flashsale.service.OrderService;
import com.blinkut.flashsale.service.InventoryReservationService;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final OrderService orderService;
    private final InventoryReservationService reservationService;

    public CheckoutController(
            OrderService orderService,
            InventoryReservationService reservationService) {

        this.orderService = orderService;
        this.reservationService = reservationService;
    }

    // Create Order and Reserve Inventory
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Order order) {

        try {
            InventoryReservation reservation =
                    reservationService.createReservation(
                            order.getStoreId(),
                            order.getProductId(),
                            order.getQuantity()
                    );

            order.setReservationId(reservation.getId());

            Order savedOrder = orderService.createOrder(order);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedOrder);

        } catch (IllegalArgumentException | IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Get Order by ID
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable Long orderId) {

        try {
            return ResponseEntity.ok(orderService.getOrder(orderId));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}
