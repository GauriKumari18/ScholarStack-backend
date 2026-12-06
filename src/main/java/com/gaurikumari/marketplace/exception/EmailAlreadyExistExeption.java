package com.gaurikumari.marketplace.exception;

public class EmailAlreadyExistExeption extends RuntimeException {
    public EmailAlreadyExistExeption(String email) {
        super("Email already exists: " + email);
    }
}
