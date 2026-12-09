package com.gaurikumari.marketplace.repository;

import com.gaurikumari.marketplace.enums.ProjectComplexity;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import com.gaurikumari.marketplace.model.Project;
import com.gaurikumari.marketplace.model.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

/**
 * Building blocks for project queries. Combine them with .and(...).
 * Every discovery query starts from visibleTo(...) so private projects can never leak through a filter.
 */
public final class ProjectSpecifications {

    private ProjectSpecifications() {
    }

    // Admins see everything. Everyone else sees:
    //   - OPEN / IN_REVIEW projects (the public marketplace)
    //   - their own projects (as client)
    //   - projects they were hired for (as assigned freelancer)
    public static Specification<Project> visibleTo(Long userId, boolean admin) {
        return (root, query, cb) -> {
            if (admin) {
                return cb.conjunction();
            }
            Join<Project, User> client = root.join("client", JoinType.LEFT);
            Join<Project, User> assigned = root.join("assignedFreelancer", JoinType.LEFT);

            return cb.or(
                    root.get("status").in(ProjectStatus.OPEN, ProjectStatus.IN_REVIEW),
                    cb.equal(client.get("id"), userId),
                    cb.equal(assigned.get("id"), userId));
        };
    }

    public static Specification<Project> hasStatus(ProjectStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Project> hasComplexity(ProjectComplexity complexity) {
        return (root, query, cb) -> cb.equal(root.get("complexity"), complexity);
    }

    public static Specification<Project> ownedBy(Long clientId) {
        return (root, query, cb) -> cb.equal(root.get("client").get("id"), clientId);
    }

    public static Specification<Project> assignedTo(Long freelancerId) {
        return (root, query, cb) -> cb.equal(root.get("assignedFreelancer").get("id"), freelancerId);
    }

    // Case-insensitive match on title, description or tech stack
    public static Specification<Project> matchesKeyword(String keyword) {
        return (root, query, cb) -> {
            String pattern = "%" + escapeLike(keyword.toLowerCase()) + "%";
            return cb.or(
                    cb.like(cb.lower(root.<String>get("title")), pattern, '\\'),
                    cb.like(cb.lower(root.<String>get("description")), pattern, '\\'),
                    cb.like(cb.lower(root.<String>get("techStack")), pattern, '\\'));
        };
    }

    // A user typing % or _ should search for those characters, not act as a wildcard
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

}