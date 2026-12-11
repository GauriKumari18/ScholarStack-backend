package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto.Request.LoginRequest;
import com.gaurikumari.marketplace.dto.Request.RegisterRequest;
import com.gaurikumari.marketplace.dto.Response.AuthResponse;
import com.gaurikumari.marketplace.dto.Response.MessageResponse;
import com.gaurikumari.marketplace.enums.UserRole;
import com.gaurikumari.marketplace.exception.EmailAlreadyExistExeption;
import com.gaurikumari.marketplace.exception.UnauthorizedOperationException;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.UserRepository;
import com.gaurikumari.marketplace.security.CustomUserDetails;
import com.gaurikumari.marketplace.security.JwtService;
import com.gaurikumari.marketplace.service.AuthService;
import com.gaurikumari.marketplace.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailVerificationService emailVerificationService;

    @Override
    @Transactional
    public MessageResponse register(RegisterRequest request) {

        // ADMIN accounts are never created through public registration
        if (request.getRole() == UserRole.ADMIN) {
            throw new UnauthorizedOperationException("Admin accounts cannot be created through registration");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistExeption(request.getEmail());
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCollegeName(request.getCollegeName());
        user.setBio(request.getBio());
        user.setRole(request.getRole());
        user.setEnabled(true);
        user.setEmailVerified(false);

        User savedUser = userRepository.save(user);

        // Token is stored hashed; the email goes out after this transaction commits
        emailVerificationService.sendVerificationEmail(savedUser);

        return new MessageResponse("Registration successful. Please check your email to verify your account.");
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        // Verifies the password first, THEN AccountStatusChecker rejects unverified / disabled
        // accounts. A JWT is only ever created after both pass.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);

        User user = principal.getUser();
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        return response;
    }

}