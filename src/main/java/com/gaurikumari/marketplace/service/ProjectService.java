package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.dto.Request.ProjectRequest;
import com.gaurikumari.marketplace.dto.Request.UpdateProjectRequest;
import com.gaurikumari.marketplace.dto.Response.ProjectResponse;

import java.util.List;

public interface ProjectService {

    ProjectResponse createProject(ProjectRequest request);

    List<ProjectResponse> getAllProjects();

    List<ProjectResponse> getAllProjectsForAdmin();

    ProjectResponse getProjectById(Long id);

    ProjectResponse updateProject(Long id, UpdateProjectRequest request);

    ProjectResponse publishProject(Long id);

    void deleteProject(Long id);

}