package com.example.demo_payments.model.repository;

import com.example.demo_payments.model.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, UUID> {
}
