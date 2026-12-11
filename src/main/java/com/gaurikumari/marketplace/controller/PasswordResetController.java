package com.gaurikumari.marketplace.controller;

import com.gaurikumari.marketplace.dto.Request.ForgotPasswordRequest;
import com.gaurikumari.marketplace.dto.Request.ResetPasswordRequest;
import com.gaurikumari.marketplace.dto.Response.MessageResponse;
import com.gaurikumari.marketplace.security.RateLimiter;
import com.gaurikumari.marketplace.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;
    private final RateLimiter rateLimiter;

    // POST /api/auth/forgot-password
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest body,
                                                          HttpServletRequest request) {
        // Limits apply whether or not the email exists, so a 429 reveals nothing
        rateLimiter.check("forgot-password:ip:" + request.getRemoteAddr(), 10, Duration.ofHours(1));
        rateLimiter.check("forgot-password:email:" + body.getEmail().trim().toLowerCase(Locale.ROOT),
                3, Duration.ofHours(1));

        passwordResetService.requestPasswordReset(body.getEmail());

        // Same answer for known and unknown emails
        return ResponseEntity.ok(new MessageResponse(
                "If an account exists for that email, a password reset link has been sent."));
    }

    // POST /api/auth/reset-password
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest body,
                                                         HttpServletRequest request) {
        // Slows down anyone trying to guess tokens
        rateLimiter.check("reset-password:ip:" + request.getRemoteAddr(), 10, Duration.ofMinutes(15));

        passwordResetService.resetPassword(body.getToken(), body.getNewPassword());
        return ResponseEntity.ok(new MessageResponse("Your password has been reset. You can now log in."));
    }

}