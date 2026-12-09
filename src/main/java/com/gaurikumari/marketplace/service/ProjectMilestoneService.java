package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.dto.Request.CreateMilestoneRequest;
import com.gaurikumari.marketplace.dto.Response.MilestoneProgressResponse;
import com.gaurikumari.marketplace.dto.Response.ProjectMilestoneResponse;

import java.util.List;

public interface ProjectMilestoneService {

    ProjectMilestoneResponse createMilestone(Long projectId, CreateMilestoneRequest request);

    List<ProjectMilestoneResponse> getProjectMilestones(Long projectId);

    MilestoneProgressResponse getProgress(Long projectId);

    // freelancer
    ProjectMilestoneResponse startMilestone(Long projectId, Long milestoneId);

    ProjectMilestoneResponse submitMilestone(Long projectId, Long milestoneId);

    // client
    ProjectMilestoneResponse approveMilestone(Long projectId, Long milestoneId);

    ProjectMilestoneResponse rejectMilestone(Long projectId, Long milestoneId);

    void deleteMilestone(Long projectId, Long milestoneId);

}