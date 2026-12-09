package com.gaurikumari.marketplace.dto.Response;

import com.gaurikumari.marketplace.enums.ProjectComplexity;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {

    private Long id;

    private String title;

    private String description;

    private Double budget;

    private String techStack;

    private Integer expectedDuration;

    private ProjectComplexity complexity;

    private ProjectStatus status;

    private Long clientId;

    private String clientName;

    private LocalDateTime createdAt;

}