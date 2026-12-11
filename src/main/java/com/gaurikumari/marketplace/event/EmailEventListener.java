package com.gaurikumari.marketplace.event;

import com.gaurikumari.marketplace.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailEventListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onEmailVerificationRequested(EmailVerificationRequestedEvent event) {
        try {
            emailService.sendVerificationEmail(event.email(), event.fullName(), event.rawToken());
        } catch (Exception e) {
            log.error("Could not send verification email for user {}: {}", event.userId(), e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onPasswordResetRequested(PasswordResetRequestedEvent event) {
        try {
            emailService.sendPasswordResetEmail(event.email(), event.fullName(), event.rawToken());
        } catch (Exception e) {
            log.error("Could not send password reset email for user {}: {}", event.userId(), e.getMessage());
        }
    }

}