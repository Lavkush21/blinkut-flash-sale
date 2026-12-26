
package com.blinkut.flashsale.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.entity.Inventory;
import com.blinkut.flashsale.repository.InventoryRepository;
import com.blinkut.flashsale.event.service.OutboxEventService;

@Service
public class InventoryService {

    private static final Logger log =
            LoggerFactory.getLogger(InventoryService.class);

    private final InventoryRepository inventoryRepository;
    private final OutboxEventService outboxEventService;

    public InventoryService(
            InventoryRepository inventoryRepository,
            OutboxEventService outboxEventService) {

        this.inventoryRepository = inventoryRepository;
        this.outboxEventService = outboxEventService;
    }

    // Add Inventory
    @Transactional
    public Inventory addInventory(Inventory inventory) {

        if (inventory == null
                || inventory.getStoreId() == null
                || inventory.getProductId() == null
                || inventory.getAvailableQuantity() == null
                || inventory.getReservedQuantity() == null) {
            throw new IllegalArgumentException(
                    "Invalid inventory details");
        }

        if (inventory.getStoreId() <= 0
                || inventory.getProductId() <= 0
                || inventory.getAvailableQuantity() < 0
                || inventory.getReservedQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Invalid inventory values");
        }

        return inventoryRepository.save(inventory);
    }

    // Get Inventory
    @Transactional(readOnly = true)
    public Inventory getInventory(Long storeId, Long productId) {

        if (storeId == null || storeId <= 0
                || productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid store ID or product ID");
        }

        return inventoryRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Inventory not found"));
    }

    // Reserve Stock
    @Transactional
    public boolean reserveStock(
            Long storeId, Long productId, Integer quantity) {

        validateStockRequest(storeId, productId, quantity);

        int updatedRows = inventoryRepository.reserveStock(
                storeId, productId, quantity);

        log.info("Inventory reserve query affected rows: {}", updatedRows);

        if (updatedRows != 1) {
            return false;
        }

        saveInventoryEvent(storeId, productId);

        return true;
    }

    // Release Stock
    @Transactional
    public void releaseStock(
            Long storeId, Long productId, Integer quantity) {

        validateStockRequest(storeId, productId, quantity);

        log.info(
                "Starting stock release: storeId={}, productId={}, quantity={}",
                storeId, productId, quantity);

        int updatedRows = inventoryRepository.releaseStock(
                storeId, productId, quantity);

        log.info("Inventory release query affected rows: {}", updatedRows);

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Unable to release reserved stock");
        }

        saveInventoryEvent(storeId, productId);

        Inventory inventory = getInventory(storeId, productId);

        log.info(
                "Inventory after release: available={}, reserved={}",
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity());

        log.info("Stock release completed successfully");
    }

    // Save inventory event in Outbox
    private void saveInventoryEvent(Long storeId, Long productId) {

        Inventory inventory = getInventory(storeId, productId);

        outboxEventService.saveInventoryEvent(
                storeId,
                productId,
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity());

        log.info(
                "Inventory event saved to Outbox: storeId={}, productId={}",
                storeId, productId);
    }

    private void validateStockRequest(
            Long storeId, Long productId, Integer quantity) {

        if (storeId == null || storeId <= 0
                || productId == null || productId <= 0
                || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Invalid stock request");
        }
    }
}
