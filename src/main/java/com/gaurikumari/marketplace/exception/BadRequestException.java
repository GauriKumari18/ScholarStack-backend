package com.gaurikumari.marketplace.exception;

// Input that passed bean validation but is still unacceptable (wrong current password, bad token, ...) -> 400
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

}