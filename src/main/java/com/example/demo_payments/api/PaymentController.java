package com.example.demo_payments.api;

import com.example.demo_payments.dto.PaymentRequestDTO;
import com.example.demo_payments.model.Payment;
import com.example.demo_payments.service.PaymentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@AllArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/authorize")
    public ResponseEntity<Payment> authorize(
            @RequestHeader("X-Request-ID") String requestId,
            @Valid @RequestBody PaymentRequestDTO request) {

        Payment payment = paymentService.synchronizedProcessPayment(requestId, request);
        return ResponseEntity.ok(payment);
    }
}
