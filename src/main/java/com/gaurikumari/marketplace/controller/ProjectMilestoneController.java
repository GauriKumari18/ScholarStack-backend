package com.gaurikumari.marketplace.controller;

import com.gaurikumari.marketplace.dto.Request.CreateMilestoneRequest;
import com.gaurikumari.marketplace.dto.Response.MilestoneProgressResponse;
import com.gaurikumari.marketplace.dto.Response.ProjectMilestoneResponse;
import com.gaurikumari.marketplace.service.ProjectMilestoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/milestones")
@RequiredArgsConstructor
public class ProjectMilestoneController {

    private final ProjectMilestoneService milestoneService;

    // POST /api/projects/{projectId}/milestones          (owning client)
    @PostMapping
    public ResponseEntity<ProjectMilestoneResponse> createMilestone(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateMilestoneRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(milestoneService.createMilestone(projectId, request));
    }

    // GET /api/projects/{projectId}/milestones           (client, assigned freelancer, admin)
    @GetMapping
    public ResponseEntity<List<ProjectMilestoneResponse>> getProjectMilestones(@PathVariable Long projectId) {
        return ResponseEntity.ok(milestoneService.getProjectMilestones(projectId));
    }

    // GET /api/projects/{projectId}/milestones/progress
    @GetMapping("/progress")
    public ResponseEntity<MilestoneProgressResponse> getProgress(@PathVariable Long projectId) {
        return ResponseEntity.ok(milestoneService.getProgress(projectId));
    }

    // PUT .../{milestoneId}/start                        (assigned freelancer)
    @PutMapping("/{milestoneId}/start")
    public ResponseEntity<ProjectMilestoneResponse> startMilestone(@PathVariable Long projectId,
                                                                   @PathVariable Long milestoneId) {
        return ResponseEntity.ok(milestoneService.startMilestone(projectId, milestoneId));
    }

    // PUT .../{milestoneId}/submit                       (assigned freelancer)
    @PutMapping("/{milestoneId}/submit")
    public ResponseEntity<ProjectMilestoneResponse> submitMilestone(@PathVariable Long projectId,
                                                                    @PathVariable Long milestoneId) {
        return ResponseEntity.ok(milestoneService.submitMilestone(projectId, milestoneId));
    }

    // PUT .../{milestoneId}/approve                      (owning client)
    @PutMapping("/{milestoneId}/approve")
    public ResponseEntity<ProjectMilestoneResponse> approveMilestone(@PathVariable Long projectId,
                                                                     @PathVariable Long milestoneId) {
        return ResponseEntity.ok(milestoneService.approveMilestone(projectId, milestoneId));
    }

    // PUT .../{milestoneId}/reject                       (owning client)
    @PutMapping("/{milestoneId}/reject")
    public ResponseEntity<ProjectMilestoneResponse> rejectMilestone(@PathVariable Long projectId,
                                                                    @PathVariable Long milestoneId) {
        return ResponseEntity.ok(milestoneService.rejectMilestone(projectId, milestoneId));
    }

    // DELETE .../{milestoneId}                           (owning client, PENDING only)
    @DeleteMapping("/{milestoneId}")
    public ResponseEntity<Void> deleteMilestone(@PathVariable Long projectId,
                                                @PathVariable Long milestoneId) {
        milestoneService.deleteMilestone(projectId, milestoneId);
        return ResponseEntity.noContent().build();
    }

}