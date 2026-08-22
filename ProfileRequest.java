package com.careerflow.careerflow_backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class ProfileRequest {
    private String name;
    private String university;
    private String branch;
    private String bio;
    private List<String> skills;
    private String profilePicture;
}