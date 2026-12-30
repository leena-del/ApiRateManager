package com.bz.apiratemanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class PaymentRequest {
	
	@NotBlank(message = "Merchant ID cannot be empty")
	private String merchantId;

	@Positive(message = "Amount must be greater than zero")
	private double amount;

	@NotBlank(message = "Algorithm cannot be empty")
	private String algorithm;

    public PaymentRequest() {
    }

    public PaymentRequest(String merchantId, double amount,
                          String algorithm) {
        this.merchantId = merchantId;
        this.amount = amount;
        this.algorithm = algorithm;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }
}