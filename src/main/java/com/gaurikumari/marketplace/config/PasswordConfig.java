package com.gaurikumari.marketplace.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    /**
     * Single source of the application's PasswordEncoder.
     * BCrypt salts every hash automatically and is deliberately slow,
     * which makes brute-forcing leaked hashes expensive.
     * Strength 12 = 2^12 hashing rounds (default is 10).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

}