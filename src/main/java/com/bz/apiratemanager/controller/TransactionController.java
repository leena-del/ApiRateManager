package com.bz.apiratemanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bz.apiratemanager.dto.TransactionRecord;
import com.bz.apiratemanager.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionRecord> getAllTransactions() {
        return transactionService.getAllTransactions();
    }
    @GetMapping("/filter")
    public List<TransactionRecord> filterTransactions(
            @RequestParam(required = false) String merchantId,
            @RequestParam(required = false) String algorithm,
            @RequestParam(required = false) String status) {

        return transactionService.filterTransactions(merchantId, algorithm, status);
    }
}