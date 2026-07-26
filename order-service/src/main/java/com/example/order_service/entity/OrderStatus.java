package com.example.order_service.entity;

public enum OrderStatus {
    CREATED,        // order row + outbox event written, not yet published
    PAYMENT_PENDING, // published to Kafka, awaiting payment-service
    PAID,           // payment-events confirmed SUCCESS
    PAYMENT_FAILED, // payment-events confirmed FAILED
    REJECTED        // failed upfront validation against product-service
}
