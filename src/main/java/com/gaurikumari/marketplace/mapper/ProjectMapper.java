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
        response.setTechStack(project.getTechStack());
        response.setExpectedDuration(project.getExpectedDuration());
        response.setComplexity(project.getComplexity());
        response.setStatus(project.getStatus());
        response.setClientId(project.getClient().getId());
        response.setClientName(project.getClient().getFullName());
        response.setSubmissionDescription(project.getSubmissionDescription());
        response.setDeliveryNotes(project.getDeliveryNotes());
        response.setSubmittedAt(project.getSubmittedAt());
        response.setCreatedAt(project.getCreatedAt());

        if (project.getAssignedFreelancer() != null) {
            response.setAssignedFreelancerId(project.getAssignedFreelancer().getId());
            response.setAssignedFreelancerName(project.getAssignedFreelancer().getFullName());
        }
        return response;
    }

}