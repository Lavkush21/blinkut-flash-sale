
package com.blinkut.flashsale.event.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.blinkut.flashsale.event.entity.OutboxEvent;
import com.blinkut.flashsale.event.repository.OutboxEventRepository;

@Service
public class OutboxPublisherService {

    private static final Logger logger =
            LoggerFactory.getLogger(OutboxPublisherService.class);

    private static final String TOPIC = "inventory-events";

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPublisherService(
            OutboxEventRepository outboxEventRepository,
            KafkaTemplate<String, String> kafkaTemplate) {

        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    // Check pending events every 5 seconds
    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxEventRepository
                        .findByStatusOrderByCreatedAtAsc("PENDING");

        for (OutboxEvent event : events) {

            try {
                kafkaTemplate.send(
                        TOPIC,
                        event.getAggregateId().toString(),
                        event.getPayload()
                ).get(10, TimeUnit.SECONDS);

                event.setStatus("PUBLISHED");
                event.setPublishedAt(LocalDateTime.now());

                outboxEventRepository.save(event);

                logger.info(
                        "Outbox event published successfully. Event ID: {}",
                        event.getId()
                );

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                logger.error("Kafka publishing interrupted", e);
                return;

            } catch (Exception e) {

                logger.error(
                        "Failed to publish outbox event ID: {}",
                        event.getId(),
                        e
                );
            }
        }
    }
}
