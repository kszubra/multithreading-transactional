package com.example.demo_payments.dto;

import com.example.demo_payments.enumeration.PaymentStatus;

public record PaymentResponseDTO(
        String paymentId,
        PaymentStatus status
) {
}
