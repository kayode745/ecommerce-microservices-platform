package com.example.order_service.kafka;

import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import com.example.order_service.event.PaymentProcessedEvent;
import com.example.order_service.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    @Autowired
    private OrderRepository orderRepository;

    @KafkaListener(topics = "payment-events", groupId = "order-service-group")
    public void onPaymentProcessed(PaymentProcessedEvent event) {
        orderRepository.findById(event.getOrderId()).ifPresentOrElse(order -> {
            order.setStatus("SUCCESS".equalsIgnoreCase(event.getStatus())
                    ? OrderStatus.PAID
                    : OrderStatus.PAYMENT_FAILED);
            order.setUpdatedAt(java.time.LocalDateTime.now());
            orderRepository.save(order);
            log.info("Order {} updated to {}", order.getId(), order.getStatus());
        }, () -> log.warn("Received payment event for unknown orderId={}", event.getOrderId()));
    }
}
