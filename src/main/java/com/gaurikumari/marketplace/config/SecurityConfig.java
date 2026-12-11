package com.gaurikumari.marketplace.config;

import com.gaurikumari.marketplace.security.AccountStatusChecker;
import com.gaurikumari.marketplace.security.CustomUserDetailsService;
import com.gaurikumari.marketplace.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder; // single bean from PasswordConfig
    private final AccountStatusChecker accountStatusChecker;

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        provider.setPreAuthenticationChecks(user -> { });
        provider.setPostAuthenticationChecks(accountStatusChecker);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationProvider authenticationProvider) {
        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // ---- Public ----
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/test").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/pricing/calculate").permitAll()

                        // ---- Admin: every method ----
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // ---- Users ----
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/users/**").authenticated()

                        // ---- Notifications (service only ever touches the caller's own) ----
                        .requestMatchers("/api/notifications/**").authenticated()

                        // ---- Milestones and delivery actions (nested under projects) ----
                        // First match wins: these must stay ABOVE the generic /api/projects/** rules below.
                        .requestMatchers(HttpMethod.POST, "/api/projects/*/milestones").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.PUT, "/api/projects/*/milestones/*/start").hasRole("FREELANCER")
                        .requestMatchers(HttpMethod.PUT, "/api/projects/*/milestones/*/submit").hasRole("FREELANCER")
                        .requestMatchers(HttpMethod.PUT, "/api/projects/*/milestones/*/approve").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.PUT, "/api/projects/*/milestones/*/reject").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.DELETE, "/api/projects/*/milestones/*").hasRole("CLIENT")

                        .requestMatchers(HttpMethod.POST, "/api/projects/*/submit").hasRole("FREELANCER")
                        .requestMatchers(HttpMethod.POST, "/api/projects/*/approve").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.POST, "/api/projects/*/cancel").hasAnyRole("CLIENT", "ADMIN")

                        // ---- Project discovery that is role-specific ----
                        .requestMatchers(HttpMethod.GET, "/api/projects/my").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.GET, "/api/projects/assigned").hasRole("FREELANCER")

                        // ---- Projects ----
                        .requestMatchers(HttpMethod.POST, "/api/projects").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/projects/**").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/projects/**").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/projects/**").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/projects/**").authenticated()

                        // ---- Bids ----
                        .requestMatchers(HttpMethod.POST, "/api/bids").hasRole("FREELANCER")
                        .requestMatchers(HttpMethod.GET, "/api/bids/my").hasRole("FREELANCER")
                        .requestMatchers(HttpMethod.GET, "/api/bids/freelancer/**").hasAnyRole("FREELANCER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/bids/project/**").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/bids/*/withdraw").hasRole("FREELANCER")
                        .requestMatchers(HttpMethod.PUT, "/api/bids/**").hasAnyRole("CLIENT", "ADMIN")

                        // ---- Everything else needs a valid token ----
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}