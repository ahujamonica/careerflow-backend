package com.careerflow.careerflow_backend.repository;

import com.careerflow.careerflow_backend.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByUserId(Long userId);
    List<JobApplication> findByUserIdAndStatus(Long userId, String status);
    List<JobApplication> findByResumeVersionId(Long resumeVersionId);
}