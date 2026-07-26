package com.example.paymentService.event;

import java.io.Serializable;

public class PaymentProcessedEvent implements Serializable {
    private Long orderId;
    private Long paymentId;
    private String status; // SUCCESS | FAILED
    private String reason;

    public PaymentProcessedEvent() {
    }

    public PaymentProcessedEvent(Long orderId, Long paymentId, String status, String reason) {
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.status = status;
        this.reason = reason;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
