package com.careerflow.careerflow_backend.repository;

import com.careerflow.careerflow_backend.entity.ResumeVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeRepository extends JpaRepository<ResumeVersion, Long> {

    /*
     * Existing method retained so current code using it does not break.
     */
    List<ResumeVersion> findByUserId(Long userId);

    /*
     * Returns only non-archived resumes belonging to the current user.
     *
     * This will be used by:
     * - Resume Manager
     * - Application resume dropdown
     *
     * Archived resumes will remain in the database but disappear
     * from normal user-facing resume lists.
     */
    List<ResumeVersion> findByUserIdAndArchivedFalseOrderByUploadDateDesc(
            Long userId
    );

    /*
     * Checks whether the current user already has a non-archived resume
     * with the same version name, ignoring uppercase/lowercase differences.
     *
     * Example:
     *
     * "V1"
     * "v1"
     *
     * are treated as duplicate active resume names.
     */
    boolean existsByUserIdAndVersionNameIgnoreCaseAndArchivedFalse(
            Long userId,
            String versionName
    );
}