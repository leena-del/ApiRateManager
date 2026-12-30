package com.bz.apiratemanager.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.bz.apiratemanager.dto.PaymentRequest;
import com.bz.apiratemanager.dto.PaymentResponse;
import com.bz.apiratemanager.dto.TransactionRecord;

@Service
public class PaymentService {

    private final RateLimiterService rateLimiterService;
    private final TransactionService transactionService;

    public PaymentService(
            RateLimiterService rateLimiterService,
            TransactionService transactionService) {

        this.rateLimiterService = rateLimiterService;
        this.transactionService = transactionService;
    }

    public PaymentResponse processPayment(PaymentRequest request) {

        long timestamp = System.currentTimeMillis();

        boolean allowed = rateLimiterService.allowRequest(
                request.getMerchantId(),
                request.getAlgorithm()
        );

        String transactionId = allowed
                ? "TXN-" + UUID.randomUUID()
                : null;

        String status = allowed ? "SUCCESS" : "BLOCKED";

        String message = allowed
                ? "Payment request allowed. Simulated payment successful."
                : "Rate limit exceeded. Payment request blocked.";

        TransactionRecord record = new TransactionRecord(
                transactionId,
                request.getMerchantId(),
                request.getAmount(),
                request.getAlgorithm(),
                allowed,
                status,
                timestamp
        );

        transactionService.addTransaction(record);

        return new PaymentResponse(
                request.getMerchantId(),
                request.getAmount(),
                request.getAlgorithm(),
                allowed,
                message,
                transactionId
        );
    }
}