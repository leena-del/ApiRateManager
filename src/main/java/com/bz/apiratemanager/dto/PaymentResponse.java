package com.bz.apiratemanager.dto;

public class PaymentResponse {

    private String merchantId;
    private double amount;
    private String algorithm;
    private boolean allowed;
    private String message;
    private String transactionId;

    public PaymentResponse() {
    }

    public PaymentResponse(String merchantId, double amount,
                           String algorithm, boolean allowed,
                           String message, String transactionId) {
        this.merchantId = merchantId;
        this.amount = amount;
        this.algorithm = algorithm;
        this.allowed = allowed;
        this.message = message;
        this.transactionId = transactionId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public double getAmount() {
        return amount;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public String getMessage() {
        return message;
    }

    public String getTransactionId() {
        return transactionId;
    }
}