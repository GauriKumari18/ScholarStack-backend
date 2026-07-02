package com.gaurikumari.marketplace.mapper;

import com.gaurikumari.marketplace.dto.Response.BidResponse;
import com.gaurikumari.marketplace.model.Bid;
import org.springframework.stereotype.Component;

@Component
public class BidMapper {

    public BidResponse toResponse(Bid bid) {
        if (bid == null) {
            return null;
        }

        BidResponse response = new BidResponse();
        response.setId(bid.getId());
        response.setProjectId(bid.getProject().getId());
        response.setProjectTitle(bid.getProject().getTitle());
        response.setFreelancerId(bid.getFreelancer().getId());
        response.setFreelancerName(bid.getFreelancer().getFullName());
        response.setProposedAmount(bid.getProposedAmount());
        response.setProposal(bid.getProposal());
        response.setEstimatedDays(bid.getEstimatedDays());
        response.setStatus(bid.getStatus());
        response.setCreatedAt(bid.getCreatedAt());
        return response;
    }

}