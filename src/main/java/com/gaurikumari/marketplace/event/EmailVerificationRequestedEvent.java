package com.gaurikumari.marketplace.event;

public record EmailVerificationRequestedEvent(Long userId, String email, String fullName, String rawToken) {

    // The raw token must never reach a log line, even by accident
    @Override
    public String toString() {
        return "EmailVerificationRequestedEvent[userId=" + userId + "]";
    }

}