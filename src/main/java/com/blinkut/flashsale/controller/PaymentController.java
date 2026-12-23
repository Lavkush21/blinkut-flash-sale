
package com.blinkut.flashsale.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blinkut.flashsale.entity.Payment;
import com.blinkut.flashsale.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Process Payment
    @PostMapping
    public ResponseEntity<?> processPayment(
            @RequestParam Long orderId,
            @RequestParam Double amount,
            @RequestParam boolean paymentSuccess) {

        try {
            Payment payment = paymentService.processPayment(
                    orderId, amount, paymentSuccess);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(payment);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Get Payment by Order ID
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getPayment(@PathVariable Long orderId) {

        try {
            return ResponseEntity.ok(
                    paymentService.getPayment(orderId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}
