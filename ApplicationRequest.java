package com.careerflow.careerflow_backend.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ApplicationRequest {
    private String company;
    private String role;
    private String packageOffered;
    private String location;
    private String source;
    private String jobLink;
    private String status;
    private LocalDate appliedDate;
    private LocalDate deadline;
    private String notes;
    private Long resumeVersionId;
}