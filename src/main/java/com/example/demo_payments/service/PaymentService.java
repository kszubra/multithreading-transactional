package com.example.demo_payments.service;

import com.example.demo_payments.dto.PaymentRequestDTO;
import com.example.demo_payments.enumeration.PaymentStatus;
import com.example.demo_payments.model.Payment;
import com.example.demo_payments.model.repository.PaymentRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Service
@AllArgsConstructor
@Slf4j
public class PaymentService {
    private final PaymentRepository repository;
    private final BankService bankService;
    private final Lock lock = new ReentrantLock();

    public Payment synchronizedProcessPayment(String requestId, PaymentRequestDTO request) {
        synchronized (lock) {
            String threadName = Thread.currentThread().getName();
            System.out.println("Aktualny wątek: " + threadName);

            Optional<Payment> existing =  repository.findByRequestId(requestId);
            if (existing.isPresent()) {
                log.info("Payment already exists for requestId: {}", requestId);
                return existing.get();
            }

            Payment savedPayment = createPaymentForSynchronized(requestId, request);
            bankService.chargeBankAccount();
            return savedPayment;
        }
    }
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Payment transactionalProcessPayment(String requestId, PaymentRequestDTO request) {
        String threadName = Thread.currentThread().getName();
        System.out.println("Aktualny wątek: " + threadName);

        Optional<Payment> existingPayment = repository.findForUpdateByRequestId(requestId);
        if (existingPayment.isPresent()) {
            return existingPayment.get();
        }

        try {
            Payment savedPayment = createPaymentForTransactional(requestId, request);
            bankService.chargeBankAccount();
            return savedPayment;
        } catch (DataIntegrityViolationException | ConstraintViolationException e) {
            log.error("Data integrity violation for requestId: {}. Error: {}", requestId, e.getMessage());
            return repository.findByRequestId(requestId).orElse(null);
        }
    }

    private Payment createPaymentForTransactional(String requestId, PaymentRequestDTO request) {
        Payment payment = new Payment();
        payment.setRequestId(requestId);
        payment.setAmount(request.amount());
        payment.setStatus(PaymentStatus.CREATED);
        return repository.save(payment);
    }

    private Payment createPaymentForSynchronized(String requestId, PaymentRequestDTO request) {
        try {
            Payment payment = new Payment();
            payment.setRequestId(requestId);
            payment.setAmount(request.amount());
            payment.setStatus(PaymentStatus.CREATED);
            return repository.save(payment);
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation for requestId: {}. Error: {}", requestId, e.getMessage());
            return repository.findByRequestId(requestId).orElseThrow(() -> new RuntimeException("Nie można znaleźć płatności po naruszeniu integralności danych"));
        }
    }
}
