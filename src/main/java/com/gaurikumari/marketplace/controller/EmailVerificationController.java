package com.gaurikumari.marketplace.controller;

import com.gaurikumari.marketplace.dto.Request.ResendVerificationRequest;
import com.gaurikumari.marketplace.dto.Response.MessageResponse;
import com.gaurikumari.marketplace.security.RateLimiter;
import com.gaurikumari.marketplace.service.EmailVerificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;
    private final RateLimiter rateLimiter;

    // GET /api/auth/verify-email?token=...   (called by the frontend page the email links to)
    @GetMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(@RequestParam String token, HttpServletRequest request) {
        rateLimiter.check("verify-email:ip:" + request.getRemoteAddr(), 20, Duration.ofMinutes(15));

        emailVerificationService.verifyEmail(token);
        return ResponseEntity.ok(new MessageResponse("Email verified. You can now log in."));
    }

    // POST /api/auth/resend-verification
    @PostMapping("/resend-verification")
    public ResponseEntity<MessageResponse> resendVerification(@Valid @RequestBody ResendVerificationRequest body,
                                                              HttpServletRequest request) {
        // Limits apply whether or not the email exists, so a 429 reveals nothing
        rateLimiter.check("resend-verification:ip:" + request.getRemoteAddr(), 10, Duration.ofHours(1));
        rateLimiter.check("resend-verification:email:" + body.getEmail().trim().toLowerCase(Locale.ROOT),
                3, Duration.ofHours(1));

        emailVerificationService.resendVerification(body.getEmail());
        return ResponseEntity.ok(new MessageResponse(
                "If an unverified account exists for that email, a new verification link has been sent."));
    }

}