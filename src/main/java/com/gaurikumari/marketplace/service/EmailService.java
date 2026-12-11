package com.gaurikumari.marketplace.service;

public interface EmailService {

    void sendVerificationEmail(String to, String fullName, String rawToken);

    void sendPasswordResetEmail(String to, String fullName, String rawToken);

}