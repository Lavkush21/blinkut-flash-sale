
package com.blinkut.flashsale.event.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blinkut.flashsale.event.entity.OutboxEvent;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, Long> {

    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(String status);

}
