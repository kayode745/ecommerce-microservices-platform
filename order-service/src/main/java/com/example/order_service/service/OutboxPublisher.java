package com.example.order_service.service;

import com.example.order_service.entity.OutboxEvent;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.kafka.OrderEventProducer;
import com.example.order_service.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Transactional outbox pattern: rather than publishing to Kafka directly
 * inside the request thread (which risks a saved order with a lost event
 * if Kafka is down), OrderService just writes a PENDING row to
 * outbox_events. This poller sweeps for PENDING rows and publishes them,
 * retrying automatically on the next tick if Kafka was unreachable.
 */
@Service
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    @Autowired
    private OutboxRepository outboxRepository;

    @Autowired
    private OrderEventProducer producer;

    @Autowired
    private ObjectMapper objectMapper;

    @Scheduled(fixedRate = 5000)
    public void publishPendingEvents() {
        List<OutboxEvent> events = outboxRepository.findByStatus("PENDING");
        if (events.isEmpty()) {
            return;
        }
        log.info("Found {} pending outbox event(s)", events.size());
        for (OutboxEvent event : events) {
            try {
                OrderCreatedEvent payload = objectMapper.readValue(event.getPayload(), OrderCreatedEvent.class);
                producer.publish(payload);
                event.setStatus("SENT");
                outboxRepository.save(event);
                log.info("Outbox event {} published and marked SENT", event.getId());
            } catch (Exception e) {
                log.warn("Failed to publish outbox event {} — will retry next sweep. Cause: {}",
                        event.getId(), e.getMessage());
            }
        }
    }
}
