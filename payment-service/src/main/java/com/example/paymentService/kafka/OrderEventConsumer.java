package com.example.paymentService.kafka;

import com.example.paymentService.event.OrderCreatedEvent;
import com.example.paymentService.service.PaymentProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    @Autowired
    private PaymentProcessingService paymentProcessingService;

    @KafkaListener(topics = "order-events", groupId = "payment-service-group")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for orderId={}", event.getOrderId());
        paymentProcessingService.processOrderPayment(event);
    }
}
