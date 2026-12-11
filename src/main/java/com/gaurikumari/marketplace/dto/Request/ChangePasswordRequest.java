package com.gaurikumari.marketplace.dto.Request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gaurikumari.marketplace.validation.StrongPassword;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @StrongPassword
    private String newPassword;

    @NotBlank(message = "Please confirm the new password")
    private String confirmNewPassword;

    @JsonIgnore
    @AssertTrue(message = "New password and confirmation do not match")
    public boolean isNewPasswordConfirmed() {
        return newPassword == null || newPassword.equals(confirmNewPassword);
    }

}