package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.dto.Request.ChangePasswordRequest;
import com.gaurikumari.marketplace.dto.Request.UpdateProfileRequest;
import com.gaurikumari.marketplace.dto.Response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse getCurrentUserProfile();

    UserResponse updateCurrentUserProfile(UpdateProfileRequest request);

    UserResponse getUserById(Long id);

    void changePassword(ChangePasswordRequest request);

    // ---- admin ----
    List<UserResponse> getAllUsers();

    UserResponse updateUserStatus(Long id, boolean enabled);

    void deleteUser(Long id);

}