package com.careerflow.careerflow_backend.service;

import com.careerflow.careerflow_backend.dto.InterviewRequest;
import com.careerflow.careerflow_backend.entity.Interview;
import com.careerflow.careerflow_backend.entity.JobApplication;
import com.careerflow.careerflow_backend.entity.User;
import com.careerflow.careerflow_backend.repository.ApplicationRepository;
import com.careerflow.careerflow_backend.repository.InterviewRepository;
import com.careerflow.careerflow_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<Interview> getAllInterviews() {
        User user = getCurrentUser();

        return interviewRepository
                .findByApplication_User_Id(user.getId());
    }

    public Interview createInterview(InterviewRequest request) {
        User currentUser = getCurrentUser();

        if (request.getApplicationId() == null) {
            throw new RuntimeException("Application ID is required");
        }

        JobApplication application = applicationRepository
                .findById(request.getApplicationId())
                .orElseThrow(() ->
                        new RuntimeException("Application not found")
                );

        if (!application.getUser().getId()
                .equals(currentUser.getId())) {
            throw new RuntimeException(
                    "You cannot create an interview for another user's application"
            );
        }

        Interview interview = Interview.builder()
                .application(application)
                .round(request.getRound())
                .mode(request.getMode())
                .interviewDate(request.getInterviewDate())
                .feedback(request.getFeedback())
                .result(
                        request.getResult() != null
                                ? request.getResult()
                                : "Pending"
                )
                .build();

        return interviewRepository.save(interview);
    }

    public Interview updateInterview(
            Long id,
            InterviewRequest request
    ) {
        User currentUser = getCurrentUser();

        Interview interview = interviewRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found")
                );

        if (!interview.getApplication().getUser().getId()
                .equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        interview.setRound(request.getRound());
        interview.setMode(request.getMode());
        interview.setInterviewDate(request.getInterviewDate());
        interview.setFeedback(request.getFeedback());
        interview.setResult(request.getResult());

        return interviewRepository.save(interview);
    }

    public void deleteInterview(Long id) {
        User currentUser = getCurrentUser();

        Interview interview = interviewRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found")
                );

        if (!interview.getApplication().getUser().getId()
                .equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        interviewRepository.delete(interview);
    }
}