package com.bz.apiratemanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bz.apiratemanager.dto.TransactionRecord;
public interface TransactionRepository extends JpaRepository<TransactionRecord, Long> {

}