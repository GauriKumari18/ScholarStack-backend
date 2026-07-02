package com.gaurikumari.marketplace.mapper;

import com.gaurikumari.marketplace.dto.Response.UserResponse;
import com.gaurikumari.marketplace.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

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
        response.setRole(user.getRole());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

}