package com.blinkut.flashsale.event.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blinkut.flashsale.event.entity.ProcessedEvent;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, Long> {

    boolean existsByEventKey(String eventKey);

}