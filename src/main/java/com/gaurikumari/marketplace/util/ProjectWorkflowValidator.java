package com.gaurikumari.marketplace.util;

import com.gaurikumari.marketplace.enums.ProjectStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
public class ProjectWorkflowValidator {


    private static final Map<ProjectStatus, Set<ProjectStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(ProjectStatus.class);

    static {


        ALLOWED_TRANSITIONS.put(ProjectStatus.DRAFT, EnumSet.of(
                ProjectStatus.OPEN,
                ProjectStatus.CANCELLED
        ));


        ALLOWED_TRANSITIONS.put(ProjectStatus.OPEN, EnumSet.of(
                ProjectStatus.IN_REVIEW,
                ProjectStatus.CANCELLED
        ));


        ALLOWED_TRANSITIONS.put(ProjectStatus.IN_REVIEW, EnumSet.of(
                ProjectStatus.ASSIGNED,
                ProjectStatus.OPEN,
                ProjectStatus.CANCELLED
        ));


        ALLOWED_TRANSITIONS.put(ProjectStatus.ASSIGNED, EnumSet.of(
                ProjectStatus.IN_PROGRESS,
                ProjectStatus.CANCELLED
        ));


        ALLOWED_TRANSITIONS.put(ProjectStatus.IN_PROGRESS, EnumSet.of(
                ProjectStatus.SUBMITTED,
                ProjectStatus.CANCELLED
        ));


        ALLOWED_TRANSITIONS.put(ProjectStatus.SUBMITTED, EnumSet.of(
                ProjectStatus.COMPLETED,
                ProjectStatus.IN_PROGRESS
        ));



        ALLOWED_TRANSITIONS.put(ProjectStatus.COMPLETED, EnumSet.noneOf(ProjectStatus.class));


        ALLOWED_TRANSITIONS.put(ProjectStatus.CANCELLED, EnumSet.noneOf(ProjectStatus.class));
    }


    public boolean isValidTransition(ProjectStatus current, ProjectStatus next) {
        if (current == null || next == null) {
            return false;
        }
        Set<ProjectStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(ProjectStatus.class));
        return allowed.contains(next);
    }


    public void validate(ProjectStatus current, ProjectStatus next) {
        if (!isValidTransition(current, next)) {
            throw new RuntimeException(
                    "Invalid status transition: " + current + " → " + next
            );
        }
    }


    public Set<ProjectStatus> getAllowedTransitions(ProjectStatus current) {
        return ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(ProjectStatus.class));
    }

}
