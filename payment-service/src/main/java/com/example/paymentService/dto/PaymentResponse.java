package com.example.paymentService.dto;

import com.example.paymentService.entity.Payment;

import java.time.LocalDateTime;

public class PaymentResponse {
    private Long id;
    private Long orderId;
    private Double amount;
    private String status;
    private String failureReason;
    private LocalDateTime createdAt;

    public static PaymentResponse from(Payment payment) {
        PaymentResponse dto = new PaymentResponse();
        dto.id = payment.getId();
        dto.orderId = payment.getOrderId();
        dto.amount = payment.getAmount();
        dto.status = payment.getStatus().name();
        dto.failureReason = payment.getFailureReason();
        dto.createdAt = payment.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Double getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getFailureReason() { return failureReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
