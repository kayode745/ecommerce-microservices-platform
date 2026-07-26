package com.example.paymentService.kafka;

import com.example.paymentService.event.PaymentProcessedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventProducer.class);
    private static final String TOPIC = "payment-events";

    @Autowired
    private KafkaTemplate<String, PaymentProcessedEvent> kafkaTemplate;

    public void publish(PaymentProcessedEvent event) {
        kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event);
        log.info("Published PaymentProcessedEvent for orderId={} status={}", event.getOrderId(), event.getStatus());
    }
}
