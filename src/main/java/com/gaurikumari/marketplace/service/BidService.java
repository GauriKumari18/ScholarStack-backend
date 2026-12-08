package com.gaurikumari.marketplace.service;

import com.gaurikumari.marketplace.dto.Request.CreateBidRequest;
import com.gaurikumari.marketplace.dto.Response.BidResponse;

import java.util.List;

public interface BidService {

    BidResponse createBid(CreateBidRequest request);

    List<BidResponse> getMyBids();

    List<BidResponse> getProjectBids(Long projectId);

    List<BidResponse> getFreelancerBids(Long freelancerId);

    List<BidResponse> getAllBids();

    BidResponse acceptBid(Long bidId);

    BidResponse rejectBid(Long bidId);

    BidResponse withdrawBid(Long bidId);

}