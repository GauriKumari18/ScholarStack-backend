package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto.Request.CreateBidRequest;
import com.gaurikumari.marketplace.dto.Response.BidResponse;
import com.gaurikumari.marketplace.enums.BidStatus;
import com.gaurikumari.marketplace.enums.NotificationType;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import com.gaurikumari.marketplace.exception.BidNotFoundException;
import com.gaurikumari.marketplace.exception.InvalidOperationException;
import com.gaurikumari.marketplace.exception.ProjectNotFoundException;
import com.gaurikumari.marketplace.exception.UserNotFoundException;
import com.gaurikumari.marketplace.mapper.BidMapper;
import com.gaurikumari.marketplace.model.Bid;
import com.gaurikumari.marketplace.model.Project;
import com.gaurikumari.marketplace.model.User;
import com.gaurikumari.marketplace.repository.BidRepository;
import com.gaurikumari.marketplace.repository.ProjectRepository;
import com.gaurikumari.marketplace.repository.UserRepository;
import com.gaurikumari.marketplace.security.AuthorizationUtil;
import com.gaurikumari.marketplace.service.BidService;
import com.gaurikumari.marketplace.service.NotificationService;
import com.gaurikumari.marketplace.util.ProjectWorkflowValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BidServiceImpl implements BidService {

    private final BidRepository bidRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final BidMapper bidMapper;
    private final AuthorizationUtil authorizationUtil;
    private final ProjectWorkflowValidator workflowValidator;
    private final NotificationService notificationService;

    // ---------------------------------------------------------------- create

    @Override
    @Transactional
    public BidResponse createBid(CreateBidRequest request) {

        authorizationUtil.requireFreelancer();

        // The bidder is always the logged-in freelancer; a freelancerId in the body is ignored
        User freelancer = authorizationUtil.getCurrentUser();
        Project project = findProject(request.getProjectId());

        if (project.getClient().getId().equals(freelancer.getId())) {
            throw new InvalidOperationException("You cannot bid on your own project");
        }
        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new InvalidOperationException("This project has been cancelled and no longer accepts bids");
        }
        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new InvalidOperationException(
                    "Bids can only be placed on OPEN projects. Current status: " + project.getStatus());
        }
        if (bidRepository.findByProjectAndFreelancer(project, freelancer).isPresent()) {
            throw new InvalidOperationException("You have already placed a bid on this project");
        }

        Bid bid = new Bid();
        bid.setProject(project);
        bid.setFreelancer(freelancer);
        bid.setProposedAmount(request.getProposedAmount());
        bid.setProposal(request.getProposal());
        bid.setEstimatedDays(request.getEstimatedDays());
        bid.setStatus(BidStatus.PENDING);
        Bid saved = bidRepository.save(bid);

        notificationService.createNotification(
                project.getClient(),
                NotificationType.NEW_BID,
                "New bid received",
                freelancer.getFullName() + " bid " + saved.getProposedAmount().toPlainString()
                        + " on \"" + project.getTitle() + "\"");

        return bidMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------ read

    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getMyBids() {
        authorizationUtil.requireFreelancer();
        User freelancer = authorizationUtil.getCurrentUser();

        return bidRepository.findByFreelancer(freelancer).stream()
                .map(bidMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getProjectBids(Long projectId) {
        Project project = findProject(projectId);
        authorizationUtil.requireProjectOwnerOrAdmin(project);

        return bidRepository.findByProject(project).stream()
                .map(bidMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getFreelancerBids(Long freelancerId) {
        authorizationUtil.requireSelfOrAdmin(freelancerId);

        User freelancer = userRepository.findById(freelancerId)
                .orElseThrow(() -> new UserNotFoundException(freelancerId));

        return bidRepository.findByFreelancer(freelancer).stream()
                .map(bidMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getAllBids() {
        authorizationUtil.requireAdmin();
        return bidRepository.findAll().stream()
                .map(bidMapper::toResponse)
                .toList();
    }

    // ------------------------------------------------------- client decisions

    // One transaction: the bid, its competitors, the project and the notifications
    // all succeed together or not at all.
    @Override
    @Transactional
    public BidResponse acceptBid(Long bidId) {
        Bid bid = findBid(bidId);
        Project project = bid.getProject();

        authorizationUtil.requireProjectOwnerOrAdmin(project);
        requirePending(bid, "accepted");

        // Only one bid can ever be accepted per project
        if (bidRepository.existsByProjectAndStatus(project, BidStatus.ACCEPTED)) {
            throw new InvalidOperationException("This project already has an accepted bid");
        }

        // Throws unless the project can move to IN_PROGRESS from its current status (OPEN or IN_REVIEW)
        workflowValidator.validate(project.getStatus(), ProjectStatus.IN_PROGRESS);

        List<Bid> projectBids = bidRepository.findByProject(project);
        for (Bid other : projectBids) {
            if (other.getId().equals(bid.getId())) {
                other.setStatus(BidStatus.ACCEPTED);
                notificationService.createNotification(
                        other.getFreelancer(),
                        NotificationType.BID_ACCEPTED,
                        "Your bid was accepted",
                        "Your bid on \"" + project.getTitle() + "\" was accepted. You can start working.");
            } else if (other.getStatus() == BidStatus.PENDING) {
                other.setStatus(BidStatus.REJECTED);
                notificationService.createNotification(
                        other.getFreelancer(),
                        NotificationType.BID_REJECTED,
                        "Your bid was not selected",
                        "The client chose another freelancer for \"" + project.getTitle() + "\".");
            }
        }

        // Hire the freelancer and start the work. An accepted project always has an assignee.
        project.setAssignedFreelancer(bid.getFreelancer());
        project.setStatus(ProjectStatus.IN_PROGRESS);

        projectRepository.save(project);
        bidRepository.saveAll(projectBids);

        return bidMapper.toResponse(bid);
    }

    @Override
    @Transactional
    public BidResponse rejectBid(Long bidId) {
        Bid bid = findBid(bidId);

        authorizationUtil.requireProjectOwnerOrAdmin(bid.getProject());
        requirePending(bid, "rejected");

        bid.setStatus(BidStatus.REJECTED);
        Bid saved = bidRepository.save(bid);

        notificationService.createNotification(
                bid.getFreelancer(),
                NotificationType.BID_REJECTED,
                "Your bid was rejected",
                "Your bid on \"" + bid.getProject().getTitle() + "\" was rejected.");

        return bidMapper.toResponse(saved);
    }

    // ---------------------------------------------------- freelancer decision

    @Override
    @Transactional
    public BidResponse withdrawBid(Long bidId) {
        Bid bid = findBid(bidId);

        authorizationUtil.requireBidOwner(bid);
        requirePending(bid, "withdrawn");

        bid.setStatus(BidStatus.WITHDRAWN);
        return bidMapper.toResponse(bidRepository.save(bid));
    }

    // ---------------------------------------------------------------- helpers

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    private Bid findBid(Long id) {
        return bidRepository.findById(id)
                .orElseThrow(() -> new BidNotFoundException(id));
    }

    private void requirePending(Bid bid, String action) {
        if (bid.getStatus() != BidStatus.PENDING) {
            throw new InvalidOperationException(
                    "Only PENDING bids can be " + action + ". Current status: " + bid.getStatus());
        }
    }

}