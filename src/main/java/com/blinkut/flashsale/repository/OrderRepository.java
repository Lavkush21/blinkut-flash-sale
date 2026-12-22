
package com.blinkut.flashsale.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blinkut.flashsale.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

}
