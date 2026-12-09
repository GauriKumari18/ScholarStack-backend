package com.gaurikumari.marketplace.dto.Request;

import com.gaurikumari.marketplace.enums.ProjectComplexity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateProjectRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @Positive(message = "Budget must be positive")
    private Double budget;

    private String techStack;

    @Positive(message = "Expected duration must be positive")
    private Integer expectedDuration;

    @NotNull(message = "Complexity is required")
    private ProjectComplexity complexity;

    // Only honored when the caller is an ADMIN creating a project for a client.
    // For everyone else the owner is the logged-in user and this field is ignored.
    private Long clientId;

}