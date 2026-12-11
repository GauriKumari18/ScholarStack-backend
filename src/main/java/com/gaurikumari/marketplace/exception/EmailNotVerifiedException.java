package com.gaurikumari.marketplace.exception;

import org.springframework.security.authentication.DisabledException;

public class EmailNotVerifiedException extends DisabledException {

    public EmailNotVerifiedException() {
        super("Please verify your email address before logging in.");
    }

}