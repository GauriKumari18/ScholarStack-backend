package com.gaurikumari.marketplace.security;

import com.gaurikumari.marketplace.enums.UserRole;
import com.gaurikumari.marketplace.exception.UnauthorizedOperationException;
import com.gaurikumari.marketplace.model.Bid;
import com.gaurikumari.marketplace.model.Project;
import com.gaurikumari.marketplace.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Single place for "who is logged in?" and "may they touch this record?".
 * Role-level rules live in SecurityConfig; object-level (ownership) rules live here.
 */
@Component
public class AuthorizationUtil {

    // ------------------------------------------------------------- identity

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new UnauthorizedOperationException("Authentication required");
        }
        return details.getUser();
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public UserRole getCurrentUserRole() {
        return getCurrentUser().getRole();
    }

    public boolean isAdmin() {
        return getCurrentUserRole() == UserRole.ADMIN;
    }

    // ------------------------------------------------------------ ownership

    // The project belongs to the logged-in client
    public boolean isProjectOwner(Project project) {
        return project.getClient().getId().equals(getCurrentUserId());
    }

    // The bid was placed by the logged-in freelancer
    public boolean isBidOwner(Bid bid) {
        return bid.getFreelancer().getId().equals(getCurrentUserId());
    }

    // ---------------------------------------------------------------- guards
    // Each throws UnauthorizedOperationException (-> 403) when the check fails.

    public void requireAdmin() {
        if (!isAdmin()) {
            throw new UnauthorizedOperationException("Administrator access required");
        }
    }

    public void requireClientOrAdmin() {
        UserRole role = getCurrentUserRole();
        if (role != UserRole.CLIENT && role != UserRole.ADMIN) {
            throw new UnauthorizedOperationException("Only clients can manage projects");
        }
    }

    public void requireFreelancer() {
        if (getCurrentUserRole() != UserRole.FREELANCER) {
            throw new UnauthorizedOperationException("Only freelancers can perform this action");
        }
    }

    public void requireProjectOwnerOrAdmin(Project project) {
        if (!isAdmin() && !isProjectOwner(project)) {
            throw new UnauthorizedOperationException("You do not have permission to manage this project");
        }
    }

    // Owner only, no admin bypass (used for withdrawing a bid)
    public void requireBidOwner(Bid bid) {
        if (!isBidOwner(bid)) {
            throw new UnauthorizedOperationException("You do not have permission to manage this bid");
        }
    }

    // Owning client only, no admin bypass
    public void requireProjectOwner(Project project) {
        if (!isProjectOwner(project)) {
            throw new UnauthorizedOperationException("Only the project's client can do this");
        }
    }

    // The freelancer hired for this project (set when a bid is accepted)
    public boolean isAssignedFreelancer(Project project) {
        return project.getAssignedFreelancer() != null
                && project.getAssignedFreelancer().getId().equals(getCurrentUserId());
    }

    public void requireAssignedFreelancer(Project project) {
        if (!isAssignedFreelancer(project)) {
            throw new UnauthorizedOperationException("Only the freelancer assigned to this project can do this");
        }
    }

    public void requireSelfOrAdmin(Long userId) {
        if (!isAdmin() && !getCurrentUserId().equals(userId)) {
            throw new UnauthorizedOperationException("You can only access your own data");
        }
    }

}