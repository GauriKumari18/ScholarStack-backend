package com.gaurikumari.marketplace.model;

import com.gaurikumari.marketplace.enums.ProjectComplexity;
import com.gaurikumari.marketplace.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", length = 3000)
    private String description;

    // Money is BigDecimal, never double
    @Column(name = "budget", precision = 12, scale = 2)
    private BigDecimal budget;

    @Column(name = "tech_stack")
    private String techStack;

    @Column(name = "expected_duration")
    private Integer expectedDuration;

    @Enumerated(EnumType.STRING)
    @Column(name = "complexity", length = 50)
    private ProjectComplexity complexity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private ProjectStatus status;

    // The client who owns the project
    @ManyToOne
    @JoinColumn(name = "client_id")
    private User client;

    // The freelancer hired for it. Null until a bid is accepted.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_freelancer_id")
    private User assignedFreelancer;

    // Delivery (filled when the freelancer submits the work)
    @Column(name = "submission_description", length = 3000)
    private String submissionDescription;

    @Column(name = "delivery_notes", length = 3000)
    private String deliveryNotes;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    // Optimistic locking: if two requests change the same project at once (e.g. two bids
    // accepted simultaneously) the second one fails instead of silently overwriting the first.
    @Version
    @Column(name = "version", nullable = false, columnDefinition = "BIGINT DEFAULT 0")
    private long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}