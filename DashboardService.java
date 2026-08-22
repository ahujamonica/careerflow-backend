package com.careerflow.careerflow_backend.service;

import com.careerflow.careerflow_backend.entity.JobApplication;
import com.careerflow.careerflow_backend.entity.ResumeVersion;
import com.careerflow.careerflow_backend.entity.User;
import com.careerflow.careerflow_backend.repository.ApplicationRepository;
import com.careerflow.careerflow_backend.repository.ResumeRepository;
import com.careerflow.careerflow_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ApplicationRepository applicationRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Map<String, Object> getDashboardStats() {
        User user = getCurrentUser();
        List<JobApplication> applications = applicationRepository.findByUserId(user.getId());

        long totalApplications = applications.size();
        long interviews = applications.stream()
                .filter(a -> List.of("OA", "TECHNICAL", "HR", "OFFER", "ACCEPTED")
                        .contains(a.getStatus()))
                .count();
        long offers = applications.stream()
                .filter(a -> List.of("OFFER", "ACCEPTED").contains(a.getStatus()))
                .count();
        long rejected = applications.stream()
                .filter(a -> "REJECTED".equals(a.getStatus()))
                .count();

        Map<String, Long> statusDistribution = applications.stream()
                .collect(Collectors.groupingBy(
                        JobApplication::getStatus,
                        Collectors.counting()
                ));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalApplications", totalApplications);
        stats.put("interviews", interviews);
        stats.put("offers", offers);
        stats.put("rejected", rejected);
        stats.put("statusDistribution", statusDistribution);
        stats.put("recentApplications", applications.stream()
                .sorted(Comparator.comparing(JobApplication::getCreatedAt).reversed())
                .limit(5)
                .collect(Collectors.toList()));

        return stats;
    }

    public List<Map<String, Object>> getResumeAnalytics() {
        User user = getCurrentUser();
        List<ResumeVersion> resumes = resumeRepository.findByUserId(user.getId());
        List<JobApplication> applications = applicationRepository.findByUserId(user.getId());

        List<Map<String, Object>> result = new ArrayList<>();

        for (ResumeVersion resume : resumes) {
            List<JobApplication> appsForResume = applications.stream()
                    .filter(a -> a.getResumeVersion() != null &&
                            a.getResumeVersion().getId().equals(resume.getId()))
                    .collect(Collectors.toList());

            long totalApplied = appsForResume.size();
            long interviewCount = appsForResume.stream()
                    .filter(a -> List.of("OA", "TECHNICAL", "HR", "OFFER", "ACCEPTED")
                            .contains(a.getStatus()))
                    .count();

            double conversionRate = totalApplied == 0 ? 0 :
                    (double) interviewCount / totalApplied * 100;

            Map<String, Object> entry = new HashMap<>();
            entry.put("versionName", resume.getVersionName());
            entry.put("isActive", resume.getIsActive());
            entry.put("totalApplied", totalApplied);
            entry.put("interviews", interviewCount);
            entry.put("conversionRate", Math.round(conversionRate * 10.0) / 10.0);

            result.add(entry);
        }

        return result;
    }
}