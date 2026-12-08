package com.gaurikumari.marketplace.controller;

import com.gaurikumari.marketplace.dto.Request.UserStatusRequest;
import com.gaurikumari.marketplace.dto.Response.BidResponse;
import com.gaurikumari.marketplace.dto.Response.ProjectResponse;
import com.gaurikumari.marketplace.dto.Response.UserResponse;
import com.gaurikumari.marketplace.service.BidService;
import com.gaurikumari.marketplace.service.ProjectService;
import com.gaurikumari.marketplace.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Every route here requires ROLE_ADMIN (SecurityConfig), and each service method re-checks it.
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final ProjectService projectService;
    private final BidService bidService;

    // GET /api/admin/users
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // GET /api/admin/projects   (includes DRAFT and CANCELLED)
    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjectsForAdmin());
    }

    // GET /api/admin/bids
    @GetMapping("/bids")
    public ResponseEntity<List<BidResponse>> getAllBids() {
        return ResponseEntity.ok(bidService.getAllBids());
    }

    // PUT /api/admin/users/{id}/status
    @PutMapping("/users/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(@PathVariable Long id,
                                                         @Valid @RequestBody UserStatusRequest request) {
        return ResponseEntity.ok(userService.updateUserStatus(id, request.getEnabled()));
    }

}