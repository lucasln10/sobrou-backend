package com.projeto.exceptions;

public class ExternalServiceTimeoutException extends RuntimeException {
    public ExternalServiceTimeoutException(String message) {
        super(message);
    }
}
