package com.example.paymentService.service;

import com.example.paymentService.entity.Payment;
import com.example.paymentService.entity.PaymentStatus;
import com.example.paymentService.event.OrderCreatedEvent;
import com.example.paymentService.event.PaymentProcessedEvent;
import com.example.paymentService.kafka.PaymentEventProducer;
import com.example.paymentService.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PaymentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);
    private final Random random = new Random();

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentEventProducer paymentEventProducer;

    /**
     * Simulates calling a real payment gateway (Stripe/PayPal/etc).
     * Idempotent: if a payment already exists for this order, it is not reprocessed.
     */
    public Payment processOrderPayment(OrderCreatedEvent event) {
        return paymentRepository.findByOrderId(event.getOrderId())
                .orElseGet(() -> {
                    Payment payment = simulateGatewayCall(event);
                    Payment saved = paymentRepository.save(payment);

                    paymentEventProducer.publish(new PaymentProcessedEvent(
                            saved.getOrderId(),
                            saved.getId(),
                            saved.getStatus().name(),
                            saved.getFailureReason()
                    ));
                    return saved;
                });
    }

    private Payment simulateGatewayCall(OrderCreatedEvent event) {
        // Simulated gateway: ~90% success rate, deterministic failure for $0 orders.
        boolean success = event.getTotalPrice() != null
                && event.getTotalPrice() > 0
                && random.nextInt(100) < 90;

        if (success) {
            log.info("Payment approved for orderId={} amount={}", event.getOrderId(), event.getTotalPrice());
            return new Payment(event.getOrderId(), event.getTotalPrice(), PaymentStatus.SUCCESS, null);
        }

        String reason = (event.getTotalPrice() == null || event.getTotalPrice() <= 0)
                ? "Invalid amount"
                : "Declined by gateway";
        log.warn("Payment failed for orderId={} reason={}", event.getOrderId(), reason);
        return new Payment(event.getOrderId(), event.getTotalPrice(), PaymentStatus.FAILED, reason);
    }
}
