package com.example.demo_payments.model.repository;

import com.example.demo_payments.model.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByRequestId(String requestId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findForUpdateByRequestId(@Param("requestId") String requestId);

    default Payment upsert(Payment payment) {
        return findForUpdateByRequestId(payment.getRequestId())
                .orElseGet(() -> saveAndFlush(payment));
    }

}
