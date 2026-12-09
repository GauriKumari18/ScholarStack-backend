package com.gaurikumari.marketplace.dto.Request;

import com.gaurikumari.marketplace.enums.ProjectComplexity;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProjectRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @Positive(message = "Budget must be positive")
    @Digits(integer = 10, fraction = 2, message = "Budget allows up to 10 digits and 2 decimals")
    private BigDecimal budget;

    private String techStack;

    @Positive(message = "Expected duration must be positive")
    private Integer expectedDuration;

    private ProjectComplexity complexity;

    // No clientId on purpose: ownership of a project can't be changed by editing it

}