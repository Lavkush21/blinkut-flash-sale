
package com.blinkut.flashsale.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blinkut.flashsale.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);
}
