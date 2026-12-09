package com.gaurikumari.marketplace.dto.Response;

import com.gaurikumari.marketplace.enums.UserRole;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    @Builder.Default
    private String tokenType = "Bearer";

    private Long userId;

    private String fullName;

    private String email;

    private UserRole role;

    private Long expiresIn;

}