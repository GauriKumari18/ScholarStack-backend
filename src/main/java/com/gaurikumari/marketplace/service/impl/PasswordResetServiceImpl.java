package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.event.PasswordResetRequestedEvent;
import com.gaurikumari.marketplace.exception.InvalidTokenException;
import com.gaurikumari.marketplace.exception.UserNotFoundException;
import com.gaurikumari.marketplace.model.PasswordResetToken;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.PasswordResetTokenRepository;
import com.gaurikumari.marketplace.repository.UserRepository;
import com.gaurikumari.marketplace.service.PasswordResetService;
import com.gaurikumari.marketplace.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUtil tokenUtil;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.security.password-reset-token-minutes:30}")
    private long expiryMinutes;

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        // Unknown or disabled accounts: do nothing, say nothing
        userRepository.findByEmail(email.trim())
                .filter(User::isEnabled)
                .ifPresent(user -> {
                    tokenRepository.invalidateAllForUser(user); // older links die

                    String rawToken = tokenUtil.generateToken();

                    PasswordResetToken token = new PasswordResetToken();
                    token.setUser(user);
                    token.setTokenHash(tokenUtil.hash(rawToken)); // only the hash is stored
                    token.setExpiryDate(LocalDateTime.now().plusMinutes(expiryMinutes));
                    token.setUsed(false);
                    tokenRepository.save(token);

                    eventPublisher.publishEvent(new PasswordResetRequestedEvent(
                            user.getId(), user.getEmail(), user.getFullName(), rawToken));
                });
    }

    @Override
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank()) {
            throw InvalidTokenException.invalid();
        }

        PasswordResetToken token = tokenRepository.findByTokenHash(tokenUtil.hash(rawToken.trim()))
                .orElseThrow(InvalidTokenException::invalid);

        if (Boolean.TRUE.equals(token.getUsed())) {
            throw InvalidTokenException.invalid();
        }
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw InvalidTokenException.expired();
        }

        Long userId = token.getUser().getId();

        // Atomic claim: single use even under concurrent requests
        if (tokenRepository.markUsed(token.getId()) == 0) {
            throw InvalidTokenException.invalid();
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setTokenVersion(user.getTokenVersion() + 1); // every JWT issued so far stops working
        userRepository.save(user);

        // Any other outstanding reset links die too
        tokenRepository.invalidateAllForUser(user);
    }

}