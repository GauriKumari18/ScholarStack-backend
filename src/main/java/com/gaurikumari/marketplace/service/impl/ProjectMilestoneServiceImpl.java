package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto.Request.CreateMilestoneRequest;
import com.gaurikumari.marketplace.dto.Response.MilestoneProgressResponse;
import com.gaurikumari.marketplace.dto.Response.ProjectMilestoneResponse;
import com.gaurikumari.marketplace.enums.MilestoneStatus;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import com.gaurikumari.marketplace.exception.InvalidOperationException;
import com.gaurikumari.marketplace.exception.MilestoneNotFoundException;
import com.gaurikumari.marketplace.exception.ProjectNotFoundException;
import com.gaurikumari.marketplace.exception.UnauthorizedOperationException;
import com.gaurikumari.marketplace.mapper.ProjectMilestoneMapper;
import com.gaurikumari.marketplace.model.Project;
import com.gaurikumari.marketplace.model.ProjectMilestone;
import com.gaurikumari.marketplace.repository.ProjectMilestoneRepository;
import com.gaurikumari.marketplace.repository.ProjectRepository;
import com.gaurikumari.marketplace.security.AuthorizationUtil;
import com.gaurikumari.marketplace.service.ProjectMilestoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProjectMilestoneServiceImpl implements ProjectMilestoneService {

    private final ProjectMilestoneRepository milestoneRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMilestoneMapper milestoneMapper;
    private final AuthorizationUtil authorizationUtil;

    // ------------------------------------------------------------ client: plan

    @Override
    @Transactional
    public ProjectMilestoneResponse createMilestone(Long projectId, CreateMilestoneRequest request) {
        Project project = findProject(projectId);
        authorizationUtil.requireProjectOwner(project);

        boolean workUnderway = project.getStatus() == ProjectStatus.ASSIGNED
                || project.getStatus() == ProjectStatus.IN_PROGRESS;
        if (project.getAssignedFreelancer() == null || !workUnderway) {
            throw new InvalidOperationException(
                    "Milestones can only be added once a freelancer is assigned and work is underway. "
                            + "Current status: " + project.getStatus());
        }

        ProjectMilestone milestone = new ProjectMilestone();
        milestone.setProject(project);
        milestone.setTitle(request.getTitle());
        milestone.setDescription(request.getDescription());
        milestone.setDueDate(request.getDueDate());
        milestone.setStatus(MilestoneStatus.PENDING);

        return milestoneMapper.toResponse(milestoneRepository.save(milestone));
    }

    @Override
    @Transactional
    public void deleteMilestone(Long projectId, Long milestoneId) {
        ProjectMilestone milestone = findMilestone(projectId, milestoneId);
        authorizationUtil.requireProjectOwner(milestone.getProject());

        if (milestone.getStatus() != MilestoneStatus.PENDING) {
            throw new InvalidOperationException(
                    "Only PENDING milestones can be deleted. Current status: " + milestone.getStatus());
        }
        milestoneRepository.delete(milestone);
    }

    // -------------------------------------------------------------------- read

    @Override
    @Transactional(readOnly = true)
    public List<ProjectMilestoneResponse> getProjectMilestones(Long projectId) {
        Project project = findProject(projectId);
        requireParticipantOrAdmin(project);

        return milestoneRepository.findByProjectOrderByDueDateAsc(project).stream()
                .map(milestoneMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MilestoneProgressResponse getProgress(Long projectId) {
        Project project = findProject(projectId);
        requireParticipantOrAdmin(project);

        long total = milestoneRepository.countByProject(project);
        long approved = milestoneRepository.countByProjectAndStatus(project, MilestoneStatus.APPROVED);
        double percentage = total == 0 ? 0.0 : Math.round(approved * 1000.0 / total) / 10.0;

        return new MilestoneProgressResponse(total, approved, percentage);
    }

    // ------------------------------------------------- assigned freelancer: do

    @Override
    @Transactional
    public ProjectMilestoneResponse startMilestone(Long projectId, Long milestoneId) {
        ProjectMilestone milestone = findMilestone(projectId, milestoneId);
        Project project = milestone.getProject();

        authorizationUtil.requireAssignedFreelancer(project);
        requireProjectInProgress(project);

        // REJECTED -> IN_PROGRESS is the rework path
        return moveTo(milestone, MilestoneStatus.IN_PROGRESS,
                EnumSet.of(MilestoneStatus.PENDING, MilestoneStatus.REJECTED), "started");
    }

    @Override
    @Transactional
    public ProjectMilestoneResponse submitMilestone(Long projectId, Long milestoneId) {
        ProjectMilestone milestone = findMilestone(projectId, milestoneId);
        Project project = milestone.getProject();

        authorizationUtil.requireAssignedFreelancer(project);
        requireProjectInProgress(project);

        return moveTo(milestone, MilestoneStatus.SUBMITTED,
                EnumSet.of(MilestoneStatus.IN_PROGRESS), "submitted");
    }

    // ------------------------------------------------------- owning client: judge

    @Override
    @Transactional
    public ProjectMilestoneResponse approveMilestone(Long projectId, Long milestoneId) {
        ProjectMilestone milestone = findMilestone(projectId, milestoneId);
        Project project = milestone.getProject();

        authorizationUtil.requireProjectOwner(project);
        requireProjectInProgress(project);

        return moveTo(milestone, MilestoneStatus.APPROVED,
                EnumSet.of(MilestoneStatus.SUBMITTED), "approved");
    }

    @Override
    @Transactional
    public ProjectMilestoneResponse rejectMilestone(Long projectId, Long milestoneId) {
        ProjectMilestone milestone = findMilestone(projectId, milestoneId);
        Project project = milestone.getProject();

        authorizationUtil.requireProjectOwner(project);
        requireProjectInProgress(project);

        return moveTo(milestone, MilestoneStatus.REJECTED,
                EnumSet.of(MilestoneStatus.SUBMITTED), "rejected");
    }

    // ---------------------------------------------------------------- helpers

    private ProjectMilestoneResponse moveTo(ProjectMilestone milestone,
                                            MilestoneStatus target,
                                            Set<MilestoneStatus> allowedFrom,
                                            String action) {
        if (!allowedFrom.contains(milestone.getStatus())) {
            throw new InvalidOperationException(
                    "Milestone cannot be " + action + ". Current status: " + milestone.getStatus());
        }
        milestone.setStatus(target);
        return milestoneMapper.toResponse(milestoneRepository.save(milestone));
    }

    // Admins may look, but only the client and the assigned freelancer take part
    private void requireParticipantOrAdmin(Project project) {
        if (!authorizationUtil.isAdmin()
                && !authorizationUtil.isProjectOwner(project)
                && !authorizationUtil.isAssignedFreelancer(project)) {
            throw new UnauthorizedOperationException("You are not a participant in this project");
        }
    }

    private void requireProjectInProgress(Project project) {
        if (project.getStatus() != ProjectStatus.IN_PROGRESS) {
            throw new InvalidOperationException(
                    "Milestones can only be updated while the project is IN_PROGRESS. Current status: "
                            + project.getStatus());
        }
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    // The milestone must belong to the project in the URL, otherwise it's treated as not found
    private ProjectMilestone findMilestone(Long projectId, Long milestoneId) {
        return milestoneRepository.findById(milestoneId)
                .filter(m -> m.getProject().getId().equals(projectId))
                .orElseThrow(() -> new MilestoneNotFoundException(milestoneId));
    }

}