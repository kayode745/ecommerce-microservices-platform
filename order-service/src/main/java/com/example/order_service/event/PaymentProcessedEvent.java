package com.example.order_service.event;

import java.io.Serializable;

public class PaymentProcessedEvent implements Serializable {
    private Long orderId;
    private Long paymentId;
    private String status;
    private String reason;

    public PaymentProcessedEvent() {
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
