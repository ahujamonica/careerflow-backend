package com.careerflow.careerflow_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "resume_versions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({
            "password",
            "applications",
            "hibernateLazyInitializer",
            "handler"
    })
    private User user;

    private String versionName;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String fileName;

    private String fileType;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] fileData;

    /*
     * Indicates the user's currently preferred/default resume.
     *
     * This is different from archived:
     * active = preferred resume
     * archived = hidden from normal use but retained for application history
     */
    @Builder.Default
    @Column(nullable = false)
    private Boolean isActive = false;

    /*
     * Soft-delete/archive flag.
     *
     * Archived resumes remain in the database so historical applications
     * can continue referencing the exact resume version originally used.
     */
    @Builder.Default
    @Column(nullable = false)
    private Boolean archived = false;

    private LocalDate uploadDate;

    @PrePersist
    public void prePersist() {

        if (this.uploadDate == null) {
            this.uploadDate = LocalDate.now();
        }

        if (this.isActive == null) {
            this.isActive = false;
        }

        if (this.archived == null) {
            this.archived = false;
        }
    }
}