
package com.blinkut.flashsale.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.entity.Payment;
import com.blinkut.flashsale.entity.PaymentStatus;
import com.blinkut.flashsale.entity.Order;
import com.blinkut.flashsale.repository.PaymentRepository;
import com.blinkut.flashsale.repository.OrderRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final InventoryReservationService reservationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            InventoryReservationService reservationService) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.reservationService = reservationService;
    }

    // Process Payment with Idempotency
    @Transactional
    public Payment processPayment(
            Long orderId,
            Double amount,
            boolean paymentSuccess) {

        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID");
        }

        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        // Check existing payment
        Payment existingPayment = paymentRepository
                .findByOrderId(orderId)
                .orElse(null);

        // Return existing payment instead of creating duplicate
        if (existingPayment != null) {
            return existingPayment;
        }

        // Find Order
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        if (order.getReservationId() == null) {
            throw new IllegalStateException(
                    "Order has no inventory reservation");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException(
                    "Order is not in PENDING status");
        }

        // Create Payment
        Payment payment = new Payment(orderId, amount);

        if (paymentSuccess) {

            // Payment Successful
            payment.setStatus(PaymentStatus.SUCCESS);

            // Confirm Inventory Reservation
            reservationService.confirmReservation(
                    order.getReservationId());

            // Confirm Order
            order.setStatus("CONFIRMED");

        } else {

            // Payment Failed
            payment.setStatus(PaymentStatus.FAILED);

            // Release Reserved Inventory
            reservationService.releaseReservation(
                    order.getReservationId());

            // Cancel Order
            order.setStatus("CANCELLED");
        }

        // Save Payment and Order
        paymentRepository.save(payment);
        orderRepository.save(order);

        return payment;
    }

    // Get Payment by Order ID
    public Payment getPayment(Long orderId) {

        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID");
        }

        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));
    }
}
