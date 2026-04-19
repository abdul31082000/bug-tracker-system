package com.bugtracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bugs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Bug title is required")
    @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotBlank(message = "Steps to reproduce are required")
    @Column(name = "steps_to_reproduce", columnDefinition = "TEXT", nullable = false)
    private String stepsToReproduce;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity = Severity.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BugStatus status = BugStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(name = "bug_type", nullable = false)
    private BugType bugType = BugType.FUNCTIONAL;

    @NotBlank(message = "Module/component is required")
    @Column(nullable = false)
    private String module;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private Reporter reportedBy;

    @Column(name = "assigned_to")
    private String assignedTo;

    @Column(name = "reported_on")
    private LocalDateTime reportedOn = LocalDateTime.now();

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @Column(name = "resolved_on")
    private LocalDateTime resolvedOn;

    @Column(name = "resolution_comment")
    private String resolutionComment;

    @Column(name = "environment")
    private String environment; // e.g. "QA", "UAT", "Production"

    @Column(name = "build_version")
    private String buildVersion;

    // Defect Lifecycle:
    // OPEN → IN_PROGRESS → RESOLVED → CLOSED
    //      → REJECTED (if not a valid bug)
    //      → REOPENED (if fix didn't work)
    public enum BugStatus {
        OPEN, IN_PROGRESS, RESOLVED, CLOSED, REJECTED, REOPENED
    }

    public enum Severity {
        CRITICAL, HIGH, MEDIUM, LOW
    }

    public enum Priority {
        CRITICAL, HIGH, MEDIUM, LOW
    }

    public enum BugType {
        FUNCTIONAL, UI, PERFORMANCE, SECURITY, REGRESSION, USABILITY
    }
}
