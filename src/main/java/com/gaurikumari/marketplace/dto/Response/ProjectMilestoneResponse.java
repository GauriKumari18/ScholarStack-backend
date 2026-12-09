package com.gaurikumari.marketplace.dto.Response;

import com.gaurikumari.marketplace.enums.MilestoneStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMilestoneResponse {

    private Long id;

    private Long projectId;

    private String title;

    private String description;

    private LocalDate dueDate;

    private MilestoneStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}