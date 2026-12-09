package com.gaurikumari.marketplace.dto.Response;

import com.gaurikumari.marketplace.enums.ProjectComplexity;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Deliberately flat and minimal: ids and display names only. No emails, passwords or entities.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {

    private Long id;

    private String title;

    private String description;

    private BigDecimal budget;

    private String techStack;

    private Integer expectedDuration;

    private ProjectComplexity complexity;

    private ProjectStatus status;

    private Long clientId;

    private String clientName;

    private Long assignedFreelancerId;

    private String assignedFreelancerName;

    private String submissionDescription;

    private String deliveryNotes;

    private LocalDateTime submittedAt;

    private LocalDateTime createdAt;

}