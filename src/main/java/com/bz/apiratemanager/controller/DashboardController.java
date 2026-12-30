package com.bz.apiratemanager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bz.apiratemanager.dto.DashboardSummary;
import com.bz.apiratemanager.service.TransactionService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final TransactionService transactionService;

    public DashboardController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/summary")
    public DashboardSummary getDashboardSummary() {

        int total = transactionService.getTotalTransactions();
        int allowed = transactionService.getAllowedTransactions();
        int blocked = transactionService.getBlockedTransactions();

        double successRate = total == 0
                ? 0.0
                : (allowed * 100.0) / total;

        double blockedRate = total == 0
                ? 0.0
                : (blocked * 100.0) / total;

        return new DashboardSummary(
                total,
                allowed,
                blocked,
                successRate,
                blockedRate
        );
    }
}