package com.careerflow.careerflow_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "interviews")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({
            "user",
            "resumeVersion",
            "hibernateLazyInitializer",
            "handler"
    })
    private JobApplication application;

    private String round;
    private String mode; // ADD THIS LINE
    private LocalDate interviewDate;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    private String result;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}