package com.gaurikumari.marketplace.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    // Registration moved to AuthController -> AuthService
    // Future: getProfile(), updateProfile(), etc.
}