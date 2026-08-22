package com.careerflow.careerflow_backend.service;

import com.careerflow.careerflow_backend.dto.ResumeRequest;
import com.careerflow.careerflow_backend.entity.ResumeVersion;
import com.careerflow.careerflow_backend.entity.User;
import com.careerflow.careerflow_backend.repository.ResumeRepository;
import com.careerflow.careerflow_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /*
     * Returns only resumes currently available for normal use.
     *
     * Archived resumes remain in the database for historical
     * application relationships.
     */
    public List<ResumeVersion> getAllResumes() {
        User user = getCurrentUser();

        return resumeRepository
                .findByUserIdAndArchivedFalseOrderByUploadDateDesc(user.getId());
    }

    public ResumeVersion createResume(
            String versionName,
            String description,
            MultipartFile file
    ) throws IOException {

        User user = getCurrentUser();

        String cleanedVersionName = validateVersionName(versionName);

        boolean duplicateExists =
                resumeRepository
                        .existsByUserIdAndVersionNameIgnoreCaseAndArchivedFalse(
                                user.getId(),
                                cleanedVersionName
                        );

        if (duplicateExists) {
            throw new RuntimeException(
                    "You already have a resume named: " + cleanedVersionName
            );
        }

        ResumeVersion resume = ResumeVersion.builder()
                .user(user)
                .versionName(cleanedVersionName)
                .description(description)
                .isActive(false)
                .archived(false)
                .build();

        if (file != null && !file.isEmpty()) {
            resume.setFileName(file.getOriginalFilename());
            resume.setFileType(file.getContentType());
            resume.setFileData(file.getBytes());
        }

        return resumeRepository.save(resume);
    }

    public ResumeVersion getResumeById(Long id) {
        User user = getCurrentUser();

        ResumeVersion resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        validateOwnership(resume, user);

        return resume;
    }

    @Transactional
    public ResumeVersion activateResume(Long id) {
        User user = getCurrentUser();

        ResumeVersion resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        validateOwnership(resume, user);

        if (Boolean.TRUE.equals(resume.getArchived())) {
            throw new RuntimeException("Archived resume cannot be activated");
        }

        List<ResumeVersion> activeResumes =
                resumeRepository
                        .findByUserIdAndArchivedFalseOrderByUploadDateDesc(
                                user.getId()
                        );

        for (ResumeVersion currentResume : activeResumes) {
            currentResume.setIsActive(false);
        }

        /*
         * Because this method is transactional and the entities are managed
         * by JPA, save() inside the loop is unnecessary.
         */
        resume.setIsActive(true);

        return resumeRepository.save(resume);
    }

    /*
     * DELETE endpoint now performs a soft delete/archive.
     *
     * We intentionally DO NOT unlink JobApplication.resumeVersion.
     * Historical applications must continue referencing the exact
     * resume version originally used.
     */
    @Transactional
    public void deleteResume(Long id) {
        User user = getCurrentUser();

        ResumeVersion resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        validateOwnership(resume, user);

        if (Boolean.TRUE.equals(resume.getArchived())) {
            throw new RuntimeException("Resume is already archived");
        }

        resume.setArchived(true);

        /*
         * An archived resume should no longer remain the user's
         * currently active/default resume.
         */
        resume.setIsActive(false);

        resumeRepository.save(resume);
    }

    public ResumeVersion updateResume(Long id, ResumeRequest request) {
        User user = getCurrentUser();

        ResumeVersion resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        validateOwnership(resume, user);

        if (Boolean.TRUE.equals(resume.getArchived())) {
            throw new RuntimeException("Archived resume cannot be updated");
        }

        String cleanedVersionName =
                validateVersionName(request.getVersionName());

        /*
         * Only perform duplicate-name validation if the user actually
         * changed the version name.
         */
        if (!resume.getVersionName().equalsIgnoreCase(cleanedVersionName)) {

            boolean duplicateExists =
                    resumeRepository
                            .existsByUserIdAndVersionNameIgnoreCaseAndArchivedFalse(
                                    user.getId(),
                                    cleanedVersionName
                            );

            if (duplicateExists) {
                throw new RuntimeException(
                        "You already have a resume named: "
                                + cleanedVersionName
                );
            }
        }

        resume.setVersionName(cleanedVersionName);
        resume.setDescription(request.getDescription());

        return resumeRepository.save(resume);
    }

    private String validateVersionName(String versionName) {

        if (versionName == null || versionName.trim().isEmpty()) {
            throw new RuntimeException("Resume version name is required");
        }

        return versionName.trim();
    }

    private void validateOwnership(ResumeVersion resume, User user) {

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
    }
}