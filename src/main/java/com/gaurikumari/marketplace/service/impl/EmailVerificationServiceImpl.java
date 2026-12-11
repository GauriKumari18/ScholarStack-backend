package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.event.EmailVerificationRequestedEvent;
import com.gaurikumari.marketplace.exception.InvalidTokenException;
import com.gaurikumari.marketplace.exception.UserNotFoundException;
import com.gaurikumari.marketplace.model.EmailVerificationToken;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.EmailVerificationTokenRepository;
import com.gaurikumari.marketplace.repository.UserRepository;
import com.gaurikumari.marketplace.service.EmailVerificationService;
import com.gaurikumari.marketplace.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final TokenUtil tokenUtil;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.security.verification-token-hours:24}")
    private long expiryHours;

    @Override
    @Transactional
    public void sendVerificationEmail(User user) {
        // Only the newest link works
        tokenRepository.invalidateAllForUser(user);

        String rawToken = tokenUtil.generateToken();

        EmailVerificationToken token = new EmailVerificationToken();
        token.setUser(user);
        token.setTokenHash(tokenUtil.hash(rawToken)); // only the hash is stored
        token.setExpiryDate(LocalDateTime.now().plusHours(expiryHours));
        token.setUsed(false);
        tokenRepository.save(token);

        eventPublisher.publishEvent(new EmailVerificationRequestedEvent(
                user.getId(), user.getEmail(), user.getFullName(), rawToken));
    }

    @Override
    @Transactional
    public void verifyEmail(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw InvalidTokenException.invalid();
        }

        EmailVerificationToken token = tokenRepository.findByTokenHash(tokenUtil.hash(rawToken.trim()))
                .orElseThrow(InvalidTokenException::invalid);

        if (Boolean.TRUE.equals(token.getUsed())) {
            throw InvalidTokenException.invalid();
        }
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw InvalidTokenException.expired();
        }

        Long userId = token.getUser().getId();

        // Atomic claim: if two requests race on the same link, exactly one gets 1 here
        if (tokenRepository.markUsed(token.getId()) == 0) {
            throw InvalidTokenException.invalid();
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        user.setEmailVerified(true);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resendVerification(String email) {
        // Unknown, already verified or disabled accounts: do nothing, say nothing
        userRepository.findByEmail(email.trim())
                .filter(user -> user.isEnabled() && !user.isEmailVerified())
                .ifPresent(this::sendVerificationEmail);
    }

}