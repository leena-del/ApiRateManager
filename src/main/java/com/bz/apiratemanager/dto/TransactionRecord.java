package com.bz.apiratemanager.dto;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions")
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transactionId;
    private String merchantId;
    private double amount;
    private String algorithm;
    private boolean allowed;
    private String status;
    private long timestamp;

    public TransactionRecord() {
    }

    public TransactionRecord(
            String transactionId,
            String merchantId,
            double amount,
            String algorithm,
            boolean allowed,
            String status,
            long timestamp) {

        this.transactionId = transactionId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.algorithm = algorithm;
        this.allowed = allowed;
        this.status = status;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getTransactionId() {
        return transactionId;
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

    public String getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }
}