package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.model.User;

public interface EmailVerificationService {


    void sendVerificationEmail(User user);

    void verifyEmail(String rawToken);


    void resendVerification(String email);

}