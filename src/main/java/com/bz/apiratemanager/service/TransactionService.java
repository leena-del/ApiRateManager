package com.bz.apiratemanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bz.apiratemanager.dto.TransactionRecord;
import com.bz.apiratemanager.repository.TransactionRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(
            TransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
    }

    public void addTransaction(TransactionRecord transaction) {
        transactionRepository.save(transaction);
    }

    public List<TransactionRecord> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public int getTotalTransactions() {
        return (int) transactionRepository.count();
    }

    public int getAllowedTransactions() {
        return (int) transactionRepository.findAll()
                .stream()
                .filter(TransactionRecord::isAllowed)
                .count();
    }

    public int getBlockedTransactions() {
        return (int) transactionRepository.findAll()
                .stream()
                .filter(transaction -> !transaction.isAllowed())
                .count();
    }

    public List<TransactionRecord> filterTransactions(
            String merchantId, String algorithm, String status) {

        String merchant = normalize(merchantId);
        String selectedAlgorithm = normalize(algorithm);
        String selectedStatus = normalize(status);

        return transactionRepository.findAll().stream()
                .filter(transaction -> merchant == null ||
                        (transaction.getMerchantId() != null &&
                         transaction.getMerchantId().equalsIgnoreCase(merchant)))
                .filter(transaction -> selectedAlgorithm == null ||
                        (transaction.getAlgorithm() != null &&
                         transaction.getAlgorithm().equalsIgnoreCase(selectedAlgorithm)))
                .filter(transaction -> selectedStatus == null ||
                        (transaction.getStatus() != null &&
                         transaction.getStatus().equalsIgnoreCase(selectedStatus)))
                .toList();
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}