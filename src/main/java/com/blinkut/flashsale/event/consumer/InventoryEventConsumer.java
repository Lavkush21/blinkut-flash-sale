
package com.blinkut.flashsale.event.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.catalog.service.CatalogSyncService;
import com.blinkut.flashsale.event.entity.ProcessedEvent;
import com.blinkut.flashsale.event.repository.ProcessedEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class InventoryEventConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(InventoryEventConsumer.class);

    private final CatalogSyncService catalogSyncService;
    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository processedEventRepository;

    public InventoryEventConsumer(
            CatalogSyncService catalogSyncService,
            ObjectMapper objectMapper,
            ProcessedEventRepository processedEventRepository) {

        this.catalogSyncService = catalogSyncService;
        this.objectMapper = objectMapper;
        this.processedEventRepository = processedEventRepository;
    }

    @KafkaListener(
            topics = "inventory-events",
            groupId = "catalog-sync-group"
    )
    @Transactional
    public void consumeInventoryEvent(String message) {

        logger.info("Received inventory event: {}", message);

        try {
            InventoryEvent event =
                    objectMapper.readValue(message, InventoryEvent.class);

            // Validate event ID
            if (event.getEventId() == null) {
                throw new IllegalArgumentException(
                        "Inventory event ID cannot be null");
            }

            if (event.getStoreId() == null ||
                    event.getProductId() == null) {
                throw new IllegalArgumentException(
                        "Store ID and Product ID cannot be null");
            }

            // Unique event key
            String eventKey = event.getEventId().toString();

            // Check duplicate event
            if (processedEventRepository.existsByEventKey(eventKey)) {

                logger.info("Duplicate event ignored: {}", eventKey);
                return;
            }

            // Synchronize Catalog
            catalogSyncService.syncInventory(
                    event.getStoreId(),
                    event.getProductId()
            );

            // Save processed event
            ProcessedEvent processedEvent =
                    new ProcessedEvent(eventKey);

            processedEventRepository.save(processedEvent);

            logger.info(
                    "Catalog updated successfully. Event ID: {}",
                    event.getEventId()
            );

        } catch (Exception e) {

            logger.error("Failed to process inventory event", e);

            throw new RuntimeException(
                    "Inventory event processing failed", e);
        }
    }

    public static class InventoryEvent {

        private Long eventId;
        private Long storeId;
        private Long productId;
        private Integer availableQuantity;
        private Integer reservedQuantity;

        public Long getEventId() {
            return eventId;
        }

        public void setEventId(Long eventId) {
            this.eventId = eventId;
        }

        public Long getStoreId() {
            return storeId;
        }

        public void setStoreId(Long storeId) {
            this.storeId = storeId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getAvailableQuantity() {
            return availableQuantity;
        }

        public void setAvailableQuantity(Integer availableQuantity) {
            this.availableQuantity = availableQuantity;
        }

        public Integer getReservedQuantity() {
            return reservedQuantity;
        }

        public void setReservedQuantity(Integer reservedQuantity) {
            this.reservedQuantity = reservedQuantity;
        }
    }
}
