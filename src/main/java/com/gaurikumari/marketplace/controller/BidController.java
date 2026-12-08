package com.gaurikumari.marketplace.controller;

import com.gaurikumari.marketplace.dto.Request.CreateBidRequest;
import com.gaurikumari.marketplace.dto.Response.BidResponse;
import com.gaurikumari.marketplace.service.BidService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bids")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    // POST /api/bids
    @PostMapping
    public ResponseEntity<BidResponse> createBid(@Valid @RequestBody CreateBidRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bidService.createBid(request));
    }

    // GET /api/bids/my   (freelancer: own bids, identified by the token)
    @GetMapping("/my")
    public ResponseEntity<List<BidResponse>> getMyBids() {
        return ResponseEntity.ok(bidService.getMyBids());
    }

    // GET /api/bids/project/{projectId}   (owning client or admin)
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<BidResponse>> getProjectBids(@PathVariable Long projectId) {
        return ResponseEntity.ok(bidService.getProjectBids(projectId));
    }

    // GET /api/bids/freelancer/{freelancerId}   (that freelancer or admin)
    @GetMapping("/freelancer/{freelancerId}")
    public ResponseEntity<List<BidResponse>> getFreelancerBids(@PathVariable Long freelancerId) {
        return ResponseEntity.ok(bidService.getFreelancerBids(freelancerId));
    }

    // PUT /api/bids/{bidId}/accept
    @PutMapping("/{bidId}/accept")
    public ResponseEntity<BidResponse> acceptBid(@PathVariable Long bidId) {
        return ResponseEntity.ok(bidService.acceptBid(bidId));
    }

    // PUT /api/bids/{bidId}/reject
    @PutMapping("/{bidId}/reject")
    public ResponseEntity<BidResponse> rejectBid(@PathVariable Long bidId) {
        return ResponseEntity.ok(bidService.rejectBid(bidId));
    }

    // PUT /api/bids/{bidId}/withdraw
    @PutMapping("/{bidId}/withdraw")
    public ResponseEntity<BidResponse> withdrawBid(@PathVariable Long bidId) {
        return ResponseEntity.ok(bidService.withdrawBid(bidId));
    }

}