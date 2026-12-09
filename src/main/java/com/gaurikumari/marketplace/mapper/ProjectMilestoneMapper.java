package com.gaurikumari.marketplace.mapper;

import com.gaurikumari.marketplace.dto.Response.ProjectMilestoneResponse;
import com.gaurikumari.marketplace.model.ProjectMilestone;
import org.springframework.stereotype.Component;

@Component
public class ProjectMilestoneMapper {

    public ProjectMilestoneResponse toResponse(ProjectMilestone milestone) {
        if (milestone == null) {
            return null;
        }

        ProjectMilestoneResponse response = new ProjectMilestoneResponse();
        response.setId(milestone.getId());
        response.setProjectId(milestone.getProject().getId());
        response.setTitle(milestone.getTitle());
        response.setDescription(milestone.getDescription());
        response.setDueDate(milestone.getDueDate());
        response.setStatus(milestone.getStatus());
        response.setCreatedAt(milestone.getCreatedAt());
        response.setUpdatedAt(milestone.getUpdatedAt());
        return response;
    }

}