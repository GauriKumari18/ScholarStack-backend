package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto. Request.UpdateProfileRequest;
import com.gaurikumari.marketplace.dto.Response.UserResponse;
import com.gaurikumari.marketplace.exception.UserNotFoundException;
import com.gaurikumari.marketplace.mapper.UserMapper;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.UserRepository;
import com.gaurikumari.marketplace.security.AuthorizationUtil;
import com.gaurikumari.marketplace.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuthorizationUtil authorizationUtil;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        return userMapper.toResponse(loadCurrentUser());
    }

    @Override
    @Transactional
    public UserResponse updateCurrentUserProfile(UpdateProfileRequest request) {
        // Always the logged-in user. There is no id parameter to tamper with.
        User user = loadCurrentUser();

        // Only these fields can change here. Role, enabled, email, rating and password
        // are never touched by the ordinary profile update.
        user.setFullName(request.getFullName());
        user.setCollegeName(request.getCollegeName());
        user.setBio(request.getBio());
        user.setProfilePicture(request.getProfilePicture());
        user.setGithubUrl(request.getGithubUrl());
        user.setLinkedinUrl(request.getLinkedinUrl());

        return userMapper.toResponse(userRepository.save(user));
    }

    // Visibility policy:
    //   self / admin      -> full profile
    //   anyone else       -> public profile (no email, no account status), enabled accounts only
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

    // The principal in the SecurityContext is a snapshot from the start of the request,
    // so reload the managed entity before reading or modifying it.
    private User loadCurrentUser() {
        Long id = authorizationUtil.getCurrentUserId();
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

}