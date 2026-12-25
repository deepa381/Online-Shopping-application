package com.ecommerce.orderservice.dto;

public class PaymentRequest {
    private Long orderId;
    private double amount;
    private String method;
    private boolean simulateFailure;

    public PaymentRequest() {
    }

    public PaymentRequest(Long orderId, double amount, String method, boolean simulateFailure) {
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.simulateFailure = simulateFailure;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public boolean isSimulateFailure() { return simulateFailure; }
    public void setSimulateFailure(boolean simulateFailure) { this.simulateFailure = simulateFailure; }
}
