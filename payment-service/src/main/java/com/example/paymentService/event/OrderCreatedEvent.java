package com.example.paymentService.event;

import java.io.Serializable;

/**
 * Mirrors the event published by order-service to the "order-events" topic.
 * NOTE: in a larger system this DTO would live in a shared "events" library
 * (or be governed by a schema registry/Avro contract) so both services can't
 * drift out of sync. Duplicating it here is a deliberate, documented
 * trade-off for a project of this size.
 */
public class OrderCreatedEvent implements Serializable {
    private Long orderId;
    private Long productId;
    private Integer quantity;
    private Double totalPrice;

    public OrderCreatedEvent() {
    }

    public OrderCreatedEvent(Long orderId, Long productId, Integer quantity, Double totalPrice) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }
}
