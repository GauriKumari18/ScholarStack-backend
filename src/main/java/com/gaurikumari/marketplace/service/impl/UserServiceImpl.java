package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto.Request.ChangePasswordRequest;
import com.gaurikumari.marketplace.dto.Request.UpdateProfileRequest;
import com.gaurikumari.marketplace.dto.Response.UserResponse;
import com.gaurikumari.marketplace.exception.BadRequestException;
import com.gaurikumari.marketplace.exception.InvalidOperationException;
import com.gaurikumari.marketplace.exception.UserNotFoundException;
import com.gaurikumari.marketplace.mapper.UserMapper;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.PasswordResetTokenRepository;
import com.gaurikumari.marketplace.repository.UserRepository;
import com.gaurikumari.marketplace.security.AuthorizationUtil;
import com.gaurikumari.marketplace.security.RateLimiter;
import com.gaurikumari.marketplace.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuthorizationUtil authorizationUtil;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RateLimiter rateLimiter;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        return userMapper.toResponse(loadCurrentUser());
    }

    @Override
    @Transactional
    public UserResponse updateCurrentUserProfile(UpdateProfileRequest request) {
        User user = loadCurrentUser();

        user.setFullName(request.getFullName());
        user.setCollegeName(request.getCollegeName());
        user.setBio(request.getBio());
        user.setProfilePicture(request.getProfilePicture());
        user.setGithubUrl(request.getGithubUrl());
        user.setLinkedinUrl(request.getLinkedinUrl());

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (authorizationUtil.isAdmin() || target.getId().equals(authorizationUtil.getCurrentUserId())) {
            return userMapper.toResponse(target);
        }
        if (!target.isEnabled()) {
            throw new UserNotFoundException(id);
        }
        return userMapper.toPublicResponse(target);
    }

    // PUT /api/users/me/change-password
    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = loadCurrentUser();

        // A stolen session must not be able to brute-force the current password
        rateLimiter.check("change-password:" + user.getId(), 5, Duration.ofMinutes(15));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BadRequestException("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1); // all existing JWTs, including this one, stop working
        userRepository.save(user);

        // A reset link requested before the change must not outlive it
        passwordResetTokenRepository.invalidateAllForUser(user);
    }

    // ------------------------------------------------------------------ admin

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        authorizationUtil.requireAdmin();
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(Long id, boolean enabled) {
        authorizationUtil.requireAdmin();

        if (authorizationUtil.getCurrentUserId().equals(id)) {
            throw new InvalidOperationException("Administrators cannot change their own account status");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        user.setEnabled(enabled);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        authorizationUtil.requireAdmin();

        if (authorizationUtil.getCurrentUserId().equals(id)) {
            throw new InvalidOperationException("Administrators cannot delete their own account");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        userRepository.delete(user);
        userRepository.flush(); // surface FK violations (user owns projects/bids) right here
    }

    private User loadCurrentUser() {
        Long id = authorizationUtil.getCurrentUserId();
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

}