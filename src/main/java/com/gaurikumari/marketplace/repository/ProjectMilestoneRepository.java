package com.gaurikumari.marketplace.repository;

import com.gaurikumari.marketplace.enums.MilestoneStatus;
import com.gaurikumari.marketplace.model.Project;
import com.gaurikumari.marketplace.model.ProjectMilestone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectMilestoneRepository extends JpaRepository<ProjectMilestone, Long> {

    List<ProjectMilestone> findByProjectOrderByDueDateAsc(Project project);

    long countByProject(Project project);

    long countByProjectAndStatus(Project project, MilestoneStatus status);

}