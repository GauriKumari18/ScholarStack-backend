package com.gaurikumari.marketplace.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // Public endpoints — no token needed
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/test").permitAll()

                        // CLIENT only
                        .requestMatchers(HttpMethod.POST, "/api/projects").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.PUT, "/api/projects/**").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.DELETE, "/api/projects/**").hasRole("CLIENT")

                        // FREELANCER only
                        .requestMatchers(HttpMethod.POST, "/api/bids").hasRole("FREELANCER")
                        .requestMatchers(HttpMethod.GET, "/api/bids/freelancer/**").hasRole("FREELANCER")

                        // CLIENT + ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/bids/project/**").hasAnyRole("CLIENT", "ADMIN")

                        // ADMIN only
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // All other requests need authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}