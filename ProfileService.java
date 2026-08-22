package com.careerflow.careerflow_backend.service;

import com.careerflow.careerflow_backend.dto.ChangePasswordRequest;
import com.careerflow.careerflow_backend.dto.ProfileRequest;
import com.careerflow.careerflow_backend.dto.ProfileResponse;
import com.careerflow.careerflow_backend.entity.User;
import com.careerflow.careerflow_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public ProfileResponse getProfile() {
        User user = getCurrentUser();
        return mapToResponse(user);
    }

    public ProfileResponse updateProfile(ProfileRequest request) {
        User user = getCurrentUser();

        if (request.getName() != null) user.setName(request.getName());
        if (request.getUniversity() != null) user.setUniversity(request.getUniversity());
        if (request.getBranch() != null) user.setBranch(request.getBranch());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getProfilePicture() != null) user.setProfilePicture(request.getProfilePicture());
        if (request.getSkills() != null) {
            user.setSkills(String.join(",", request.getSkills()));
        }

        userRepository.save(user);
        return mapToResponse(user);
    }

    public void changePassword(ChangePasswordRequest request) {
        User user = getCurrentUser();

        if (request.getCurrentPassword() == null || request.getNewPassword() == null
                || request.getNewPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current and new password are required");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        if (request.getNewPassword().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be at least 8 characters");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private ProfileResponse mapToResponse(User user) {
        List<String> skillsList = (user.getSkills() != null && !user.getSkills().isEmpty())
                ? Arrays.asList(user.getSkills().split(","))
                : Collections.emptyList();

        return ProfileResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .university(user.getUniversity())
                .branch(user.getBranch())
                .bio(user.getBio())
                .skills(skillsList)
                .profilePicture(user.getProfilePicture())
                .build();
    }
}