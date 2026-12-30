package com.bz.apiratemanager.dto;

public class DashboardSummary {

    private int totalTransactions;
    private int allowedTransactions;
    private int blockedTransactions;

    private double successRate;
    private double blockedRate;

    public DashboardSummary(
            int totalTransactions,
            int allowedTransactions,
            int blockedTransactions,
            double successRate,
            double blockedRate) {

        this.totalTransactions = totalTransactions;
        this.allowedTransactions = allowedTransactions;
        this.blockedTransactions = blockedTransactions;
        this.successRate = successRate;
        this.blockedRate = blockedRate;
    }

    public int getTotalTransactions() {
        return totalTransactions;
    }

    public int getAllowedTransactions() {
        return allowedTransactions;
    }

    public int getBlockedTransactions() {
        return blockedTransactions;
    }

    public double getSuccessRate() {
        return successRate;
    }

    public double getBlockedRate() {
        return blockedRate;
    }
}