package com.careerflow.careerflow_backend.dto;

import lombok.Data;
import java.time.LocalDate ;

@Data
public class InterviewRequest {
    private Long applicationId;
    private String round;
    private String mode;
    private LocalDate  interviewDate;
    private String feedback;
    private String result;
}