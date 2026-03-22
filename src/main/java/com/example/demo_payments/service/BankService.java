package com.example.demo_payments.service;

import com.example.demo_payments.model.BankTransaction;
import com.example.demo_payments.model.repository.BankTransactionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
@AllArgsConstructor
@Slf4j
public class BankService {

    private final BankTransactionRepository bankTransactionRepository;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String chargeBankAccount() {
        log.info("Charging bank account...");
        boolean apiSuccess = simulateApiCall();
        if (apiSuccess) {
            BankTransaction transaction = new BankTransaction();
            return bankTransactionRepository.saveAndFlush(transaction).getId().toString();
        } else {
            throw new RuntimeException("Failed to charge bank account due to API error");
        }
    }

    private boolean simulateApiCall() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }

        return new SecureRandom().nextInt(101) < 90;
    }
}
