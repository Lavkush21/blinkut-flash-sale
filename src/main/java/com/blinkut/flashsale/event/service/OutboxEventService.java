
package com.blinkut.flashsale.event.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.event.entity.OutboxEvent;
import com.blinkut.flashsale.event.repository.OutboxEventRepository;

@Service
public class OutboxEventService {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxEventService(
            OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional
    public OutboxEvent saveInventoryEvent(
            Long storeId,
            Long productId,
            Integer availableQuantity,
            Integer reservedQuantity) {

        OutboxEvent event = new OutboxEvent(
                "INVENTORY",
                productId,
                "INVENTORY_UPDATED",
                "{}"
        );

        // First save to generate database ID
        event = outboxEventRepository.saveAndFlush(event);

        // Add unique event ID to payload
        String payload = "{"
                + "\"eventId\":" + event.getId() + ","
                + "\"storeId\":" + storeId + ","
                + "\"productId\":" + productId + ","
                + "\"availableQuantity\":" + availableQuantity + ","
                + "\"reservedQuantity\":" + reservedQuantity
                + "}";

        event.setPayload(payload);

        return outboxEventRepository.save(event);
    }
}
