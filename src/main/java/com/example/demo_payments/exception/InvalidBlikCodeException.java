package com.example.demo_payments.exception;

public class InvalidBlikCodeException extends RuntimeException {
    public InvalidBlikCodeException(String message) {
        super(message);
    }
}
