package com.gaurikumari.marketplace.security;

import com.gaurikumari.marketplace.exception.EmailNotVerifiedException;
import com.gaurikumari.marketplace.model.User;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsChecker;
import org.springframework.stereotype.Component;

/**
 * Runs AFTER the password has been verified (see SecurityConfig).
 * Spring's default would reject disabled accounts BEFORE checking the password, which lets anyone
 * learn "this email exists and is unverified" without knowing the password.
 */
@Component
public class AccountStatusChecker implements UserDetailsChecker {

    @Override
    public void check(UserDetails userDetails) {
        if (!(userDetails instanceof CustomUserDetails details)) {
            return;
        }
        User user = details.getUser();

        if (!user.isEnabled()) {
            throw new DisabledException("Your account has been disabled. Please contact support.");
        }
        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException();
        }
    }

}