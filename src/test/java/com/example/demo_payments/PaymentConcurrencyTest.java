package com.example.demo_payments;

import com.example.demo_payments.dto.PaymentRequestDTO;
import com.example.demo_payments.model.repository.BankTransactionRepository;
import com.example.demo_payments.model.repository.PaymentRepository;
import com.example.demo_payments.service.BankService;
import com.example.demo_payments.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class PaymentConcurrencyTest {
    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BankService bankService;

    @Autowired
    private BankTransactionRepository bankTransactionRepository;


    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();
        bankTransactionRepository.deleteAll();
    }

    @Test
    void shouldHandleConcurrentRequestsSynchronized() throws InterruptedException {
        // GIVEN
        String requestId = "unique-req-123-sync";
        BigDecimal amount = new BigDecimal("100.00");
        PaymentRequestDTO paymentRequestDTO = new PaymentRequestDTO("123456", amount, "merchant-001");
        int threadCount = 50;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);

        // WHEN
        for (int i = 0; i < threadCount; i++) {
            executor.execute(() -> {
                try {
                    latch.await();
                    paymentService.synchronizedProcessPayment(requestId, paymentRequestDTO);
                    System.out.println("Wątek zakończył się sukcesem");
                } catch (Exception e) {
                    System.err.println("Wątek napotkał błąd: " + e.getMessage());
                }
            });
        }

        latch.countDown();
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        // THEN
        long dbPaymentCount = paymentRepository.count();
        long dbBAnkTransactionCount = bankTransactionRepository.count();

        assertEquals(1, dbPaymentCount, "W bazie powinien znajdować się dokładnie jeden rekord dla tego requestId");
        assertEquals(1, dbBAnkTransactionCount, "W bazie powinien znajdować się dokładnie jeden rekord dla tranzakcji bankowej");
    }

    @Test
    void shouldHandleConcurrentRequestsTransactional() throws InterruptedException {
        // GIVEN
        String requestId = "unique-req-123-trans";
        BigDecimal amount = new BigDecimal("100.00");
        PaymentRequestDTO paymentRequestDTO = new PaymentRequestDTO("123456", amount, "merchant-001");
        int threadCount = 50;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        // WHEN
        for (int i = 0; i < threadCount; i++) {
            executor.execute(() -> {
                try {
                    latch.await();
                    paymentService.transactionalProcessPayment(requestId, paymentRequestDTO);
                    successCount.incrementAndGet();
                    System.out.println("Wątek zakończył się sukcesem");
                } catch (Exception e) {
                    System.err.println("Wątek napotkał błąd: " + e.getMessage());
                    errorCount.incrementAndGet();
                }
            });
        }

        latch.countDown();
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        // THEN
        long dbPaymentCount = paymentRepository.count();
        long dbBAnkTransactionCount = bankTransactionRepository.count();

        assertEquals(1, dbPaymentCount, "W bazie powinien znajdować się dokładnie jeden rekord dla tego requestId");
        assertEquals(1, dbBAnkTransactionCount, "W bazie powinien znajdować się dokładnie jeden rekord dla tranzakcji bankowej");
    }
}