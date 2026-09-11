package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.dto.Request.LoginRequest;
import com.gaurikumari.marketplace.dto.Request.RegisterRequest;
import com.gaurikumari.marketplace.dto.Response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

}