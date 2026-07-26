package com.example.paymentService.service;

import com.example.paymentService.entity.Payment;
import com.example.paymentService.entity.PaymentStatus;
import com.example.paymentService.event.OrderCreatedEvent;
import com.example.paymentService.kafka.PaymentEventProducer;
import com.example.paymentService.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentProcessingServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentEventProducer paymentEventProducer;

    @InjectMocks
    private PaymentProcessingService paymentProcessingService;

    @Test
    void processOrderPayment_isIdempotent_whenPaymentAlreadyExists() {
        OrderCreatedEvent event = new OrderCreatedEvent(1L, 10L, 2, 51.98);
        Payment existing = new Payment(1L, 51.98, PaymentStatus.SUCCESS, null);
        when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.of(existing));

        Payment result = paymentProcessingService.processOrderPayment(event);

        assertEquals(existing, result);
        verify(paymentRepository, never()).save(any());
        verify(paymentEventProducer, never()).publish(any());
    }

    @Test
    void processOrderPayment_marksFailed_whenAmountIsZero() {
        OrderCreatedEvent event = new OrderCreatedEvent(2L, 10L, 1, 0.0);
        when(paymentRepository.findByOrderId(2L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setOrderId(2L);
            return p;
        });

        Payment result = paymentProcessingService.processOrderPayment(event);

        assertEquals(PaymentStatus.FAILED, result.getStatus());
        assertEquals("Invalid amount", result.getFailureReason());

        ArgumentCaptor<com.example.paymentService.event.PaymentProcessedEvent> captor =
                ArgumentCaptor.forClass(com.example.paymentService.event.PaymentProcessedEvent.class);
        verify(paymentEventProducer).publish(captor.capture());
        assertEquals("FAILED", captor.getValue().getStatus());
    }

    @Test
    void processOrderPayment_savesAndPublishes_onNewOrder() {
        OrderCreatedEvent event = new OrderCreatedEvent(3L, 10L, 1, 100.0);
        when(paymentRepository.findByOrderId(3L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = paymentProcessingService.processOrderPayment(event);

        assertEquals(3L, result.getOrderId());
        assertNotNull(result.getStatus());
        verify(paymentRepository).save(any(Payment.class));
        verify(paymentEventProducer).publish(any());
    }
}
