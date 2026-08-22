package com.careerflow.careerflow_backend.service;

import com.careerflow.careerflow_backend.dto.ApplicationRequest;
import com.careerflow.careerflow_backend.entity.JobApplication;
import com.careerflow.careerflow_backend.entity.ResumeVersion;
import com.careerflow.careerflow_backend.entity.User;
import com.careerflow.careerflow_backend.repository.ApplicationRepository;
import com.careerflow.careerflow_backend.repository.InterviewRepository;
import com.careerflow.careerflow_backend.repository.ResumeRepository;
import com.careerflow.careerflow_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final InterviewRepository interviewRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<JobApplication> getAllApplications() {
        User user = getCurrentUser();
        return applicationRepository.findByUserId(user.getId());
    }

    public JobApplication getApplicationById(Long id) {
        JobApplication app = applicationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Application not found")
                );

        validateOwnership(app);

        return app;
    }

    public JobApplication createApplication(ApplicationRequest request) {
        User user = getCurrentUser();



        ResumeVersion resumeVersion =
                resolveSelectedResume(request.getResumeVersionId(), user);

        JobApplication app = JobApplication.builder()
                .user(user)
                .resumeVersion(resumeVersion)
                .company(request.getCompany())
                .role(request.getRole())
                .packageOffered(request.getPackageOffered())
                .location(request.getLocation())
                .source(request.getSource())
                .jobLink(request.getJobLink())
                .status(
                        request.getStatus() != null
                                ? request.getStatus()
                                : "SAVED"
                )
                .appliedDate(request.getAppliedDate())
                .deadline(request.getDeadline())
                .notes(request.getNotes())
                .build();

        return applicationRepository.save(app);
    }

    public JobApplication updateApplication(
            Long id,
            ApplicationRequest request
    ) {
        JobApplication app = getApplicationById(id);
        User user = getCurrentUser();

        app.setCompany(request.getCompany());
        app.setRole(request.getRole());
        app.setPackageOffered(request.getPackageOffered());
        app.setLocation(request.getLocation());
        app.setSource(request.getSource());
        app.setJobLink(request.getJobLink());
        app.setAppliedDate(request.getAppliedDate());
        app.setDeadline(request.getDeadline());
        app.setNotes(request.getNotes());

        if (request.getStatus() != null) {
            app.setStatus(request.getStatus());
        }

        /*
         * Current API semantics:
         *
         * null resumeVersionId means:
         * "do not change the existing resume relationship".
         *
         * We keep this behavior for now so existing frontend
         * update requests do not unexpectedly remove resumes.
         */
        if (request.getResumeVersionId() != null) {

            ResumeVersion resumeVersion =
                    resolveSelectedResume(
                            request.getResumeVersionId(),
                            user
                    );

            app.setResumeVersion(resumeVersion);
        }

        return applicationRepository.save(app);
    }

    public JobApplication updateStatus(Long id, String status) {
        JobApplication app = getApplicationById(id);

        app.setStatus(status);

        return applicationRepository.save(app);
    }

    @Transactional
    public void deleteApplication(Long id) {
        JobApplication app = getApplicationById(id);

        /*
         * Interviews reference the application using a foreign key.
         * Delete them first so MySQL permits application deletion.
         */
        interviewRepository.deleteAll(
                interviewRepository.findByApplicationId(id)
        );

        applicationRepository.delete(app);
    }

    /*
     * Resolves the exact resume selected by the user.
     *
     * The frontend sends the internal database ID.
     * The user only sees the human-readable versionName.
     */
    private ResumeVersion resolveSelectedResume(
            Long resumeVersionId,
            User user
    ) {
        if (resumeVersionId == null) {
            return null;
        }

        ResumeVersion resume = resumeRepository
                .findById(resumeVersionId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Selected resume does not exist"
                        )
                );

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You cannot use another user's resume"
            );
        }

        if (Boolean.TRUE.equals(resume.getArchived())) {
            throw new RuntimeException(
                    "Selected resume has been archived"
            );
        }

        return resume;
    }

    private void validateOwnership(JobApplication app) {
        User currentUser = getCurrentUser();

        if (!app.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
    }
}