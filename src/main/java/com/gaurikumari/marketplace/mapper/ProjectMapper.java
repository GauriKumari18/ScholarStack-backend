package com.gaurikumari.marketplace.mapper;

import com.gaurikumari.marketplace.dto.Response.ProjectResponse;
import com.gaurikumari.marketplace.model.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }

        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setBudget(project.getBudget());
        response.setTechStack(String.valueOf(project.getTechStack()));
        response.setExpectedDuration(project.getExpectedDuration());
        response.setComplexity(project.getComplexity());
        response.setStatus(String.valueOf(project.getStatus()));
        response.setClientId(project.getClient().getId());
        response.setClientName(project.getClient().getFullName());
        response.setCreatedAt(project.getCreatedAt());
        return response;
    }

}