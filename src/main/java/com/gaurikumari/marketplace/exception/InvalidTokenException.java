package com.gaurikumari.marketplace.exception;

public class InvalidTokenException extends BadRequestException {

    private InvalidTokenException(String message) {
        super(message);
    }

    public static InvalidTokenException invalid() {
        return new InvalidTokenException("This link is invalid or has already been used.");
    }

    public static InvalidTokenException expired() {
        return new InvalidTokenException("This link has expired. Please request a new one.");
    }

}