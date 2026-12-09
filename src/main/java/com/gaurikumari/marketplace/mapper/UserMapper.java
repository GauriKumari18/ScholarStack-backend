package com.gaurikumari.marketplace.mapper;

import com.gaurikumari.marketplace.dto.Response.UserResponse;
import com.gaurikumari.marketplace.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // Full view: the user themself, and admins
    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setCollegeName(user.getCollegeName());
        response.setBio(user.getBio());
        response.setRating(user.getRating());
        response.setProfilePicture(user.getProfilePicture());
        response.setGithubUrl(user.getGithubUrl());
        response.setLinkedinUrl(user.getLinkedinUrl());
        response.setRole(user.getRole());
        response.setEnabled(user.isEnabled());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    // Public view of someone  profile: no email, no account status
    public UserResponse toPublicResponse(User user) {
        UserResponse response = toResponse(user);
        if (response != null) {
            response.setEmail(null);
            response.setEnabled(null);
        }
        return response;
    }

}