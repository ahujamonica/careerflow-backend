package com.careerflow.careerflow_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({
            "password",
            "applications",
            "hibernateLazyInitializer",
            "handler"
    })
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "resume_version_id")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({
            "user",
            "fileData",
            "hibernateLazyInitializer",
            "handler"
    })
    private ResumeVersion resumeVersion;

    private String company;
    private String role;
    private String packageOffered;
    private String location;
    private String source;
    private String jobLink;

    @Column(name = "status")
    private String status = "SAVED";

    private LocalDate appliedDate;
    private LocalDate deadline;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) this.status = "SAVED";
    }
}