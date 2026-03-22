package com.example.demo_payments.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequestDTO(
        @NotNull @Pattern(regexp = "\\d{6}") String blikCode,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String merchantId
) {}
