package com.gaurikumari.marketplace.dto.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ordinary profile update. Deliberately has NO role, enabled, email, rating or password fields:
 * Jackson can't bind what the class doesn't declare, so those can't be smuggled in.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    private String fullName;

    @Size(max = 200, message = "College name must be at most 200 characters")
    private String collegeName;

    @Size(max = 2000, message = "Bio must be at most 2000 characters")
    private String bio;

    @Size(max = 255, message = "Profile picture URL is too long")
    private String profilePicture;

    @Size(max = 255, message = "GitHub URL is too long")
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL is too long")
    private String linkedinUrl;

}