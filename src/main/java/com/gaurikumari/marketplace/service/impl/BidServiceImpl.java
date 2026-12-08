package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.dto.Request.CreateBidRequest;
import com.gaurikumari.marketplace.dto.Response.BidResponse;
import com.gaurikumari.marketplace.enums.BidStatus;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import com.gaurikumari.marketplace.exception.BidNotFoundException;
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

    // ---------------------------------------------------------------- create

    @Override
    @Transactional
    public BidResponse createBid(CreateBidRequest request) {

        authorizationUtil.requireFreelancer();

        // The bidder is always the logged-in freelancer; a freelancerId in the body is ignored.
        User freelancer = authorizationUtil.getCurrentUser();
        Project project = findProject(request.getProjectId());

        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new InvalidOperationException("This project has been cancelled and no longer accepts bids");
        }
        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new InvalidOperationException(
                    "Bids can only be placed on OPEN projects. Current status: " + project.getStatus());
        }

        // One bid per freelancer per project (a withdrawn bid still counts)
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

        return bidMapper.toResponse(bidRepository.save(bid));
    }

    // ------------------------------------------------------------------ read

    // Freelancer: their own bids. The id comes from the token, never from the URL.
    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getMyBids() {
        authorizationUtil.requireFreelancer();
        User freelancer = authorizationUtil.getCurrentUser();

        return bidRepository.findByFreelancer(freelancer).stream()
                .map(bidMapper::toResponse)
                .toList();
    }

    // Client: bids on their own project only. Admin: any project.
    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getProjectBids(Long projectId) {
        Project project = findProject(projectId);
        authorizationUtil.requireProjectOwnerOrAdmin(project);

        return bidRepository.findByProject(project).stream()
                .map(bidMapper::toResponse)
                .toList();
    }

    // Freelancer: only themself. Admin: anyone.
    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getFreelancerBids(Long freelancerId) {
        authorizationUtil.requireSelfOrAdmin(freelancerId); // authorize before looking anything up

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

    @Override
    @Transactional
    public BidResponse acceptBid(Long bidId) {
        Bid bid = findBid(bidId);
        Project project = bid.getProject();

        authorizationUtil.requireProjectOwnerOrAdmin(project);
        requirePending(bid, "accepted");

        // Throws unless the project can move to ASSIGNED from its current status (OPEN or IN_REVIEW)
        workflowValidator.validate(project.getStatus(), ProjectStatus.ASSIGNED);

        // Winner -> ACCEPTED. Every other PENDING bid -> REJECTED. Withdrawn/rejected ones stay as they are.
        List<Bid> projectBids = bidRepository.findByProject(project);
        for (Bid other : projectBids) {
            if (other.getId().equals(bid.getId())) {
                other.setStatus(BidStatus.ACCEPTED);
            } else if (other.getStatus() == BidStatus.PENDING) {
                other.setStatus(BidStatus.REJECTED);
            }
        }
        project.setStatus(ProjectStatus.ASSIGNED);

        projectRepository.save(project);
        bidRepository.saveAll(projectBids);

        return bidMapper.toResponse(bid);
    }

    @Override
    @Transactional
    public BidResponse rejectBid(Long bidId) {
        Bid bid = findBid(bidId);

        authorizationUtil.requireProjectOwnerOrAdmin(bid.getProject());
        requirePending(bid, "rejected"); // accepted / withdrawn / already rejected bids are refused

        bid.setStatus(BidStatus.REJECTED);
        return bidMapper.toResponse(bidRepository.save(bid));
    }

    // ---------------------------------------------------- freelancer decision

    @Override
    @Transactional
    public BidResponse withdrawBid(Long bidId) {
        Bid bid = findBid(bidId);

        authorizationUtil.requireBidOwner(bid); // the bid's own freelancer only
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