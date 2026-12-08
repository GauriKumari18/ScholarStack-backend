package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto.Request.ProjectRequest;
import com.gaurikumari.marketplace.dto.Request.UpdateProjectRequest;
import com.gaurikumari.marketplace.dto.Response.ProjectResponse;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import com.gaurikumari.marketplace.exception.ProjectNotFoundException;
import com.gaurikumari.marketplace.exception.UserNotFoundException;
import com.gaurikumari.marketplace.mapper.ProjectMapper;
import com.gaurikumari.marketplace.model.Project;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.ProjectRepository;
import com.gaurikumari.marketplace.repository.UserRepository;
import com.gaurikumari.marketplace.security.AuthorizationUtil;
import com.gaurikumari.marketplace.service.ProjectService;
import com.gaurikumari.marketplace.util.ProjectWorkflowValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;
    private final AuthorizationUtil authorizationUtil;
    private final ProjectWorkflowValidator workflowValidator;

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {

        authorizationUtil.requireClientOrAdmin(); // freelancers can't create projects

        // The owner is the logged-in user; the clientId in the body is not trusted.
        // Only an ADMIN may create a project on behalf of another client.
        User client = authorizationUtil.getCurrentUser();
        if (authorizationUtil.isAdmin() && request.getClientId() != null) {
            client = userRepository.findById(request.getClientId())
                    .orElseThrow(() -> new UserNotFoundException(request.getClientId()));
        }

        Project project = new Project();
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setBudget(request.getBudget());
        project.setTechStack(request.getTechStack());
        project.setExpectedDuration(request.getExpectedDuration());
        project.setComplexity(request.getComplexity());
        project.setClient(client);
        project.setStatus(ProjectStatus.DRAFT);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .filter(this::canView)
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjectsForAdmin() {
        authorizationUtil.requireAdmin();
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        Project project = findProject(id);

        // 404 instead of 403 so hidden projects don't reveal that they exist
        if (!canView(project)) {
            throw new ProjectNotFoundException(id);
        }
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, UpdateProjectRequest request) {
        authorizationUtil.requireClientOrAdmin();
        Project project = findProject(id);
        authorizationUtil.requireProjectOwnerOrAdmin(project);

        // Once work is assigned, completed or cancelled, scope and budget are locked
        if (project.getStatus() != ProjectStatus.DRAFT && project.getStatus() != ProjectStatus.OPEN) {
            throw new InvalidOperationException(
                    "Only DRAFT or OPEN projects can be edited. Current status: " + project.getStatus());
        }

        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setBudget(request.getBudget());
        project.setTechStack(request.getTechStack());
        project.setExpectedDuration(request.getExpectedDuration());
        project.setComplexity(request.getComplexity());

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse publishProject(Long id) {
        authorizationUtil.requireClientOrAdmin();
        Project project = findProject(id);
        authorizationUtil.requireProjectOwnerOrAdmin(project);

        workflowValidator.validate(project.getStatus(), ProjectStatus.OPEN); // DRAFT -> OPEN only

        project.setStatus(ProjectStatus.OPEN);
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        authorizationUtil.requireClientOrAdmin();
        Project project = findProject(id);
        authorizationUtil.requireProjectOwnerOrAdmin(project);

        // Only drafts can be erased. Anything that was ever visible may carry bids
        // (including an accepted one) or history, and must be cancelled instead.
        if (project.getStatus() != ProjectStatus.DRAFT) {
            throw new InvalidOperationException(
                    "Only DRAFT projects can be deleted. Cancel the project instead. Current status: "
                            + project.getStatus());
        }

        projectRepository.delete(project);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    // DRAFT and CANCELLED projects are visible only to their owner and admins
    private boolean canView(Project project) {
        boolean hidden = project.getStatus() == ProjectStatus.DRAFT
                || project.getStatus() == ProjectStatus.CANCELLED;
        return !hidden || authorizationUtil.isAdmin() || authorizationUtil.isProjectOwner(project);
    }

}