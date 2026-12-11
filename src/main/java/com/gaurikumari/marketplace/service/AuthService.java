package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.dto.Request.LoginRequest;
import com.gaurikumari.marketplace.dto.Request.RegisterRequest;
import com.gaurikumari.marketplace.dto.Response.AuthResponse;
import com.gaurikumari.marketplace.dto.Response.MessageResponse;

public interface AuthService {

    // Creates an UNVERIFIED account and emails a verification link. No token is issued.
    MessageResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

}