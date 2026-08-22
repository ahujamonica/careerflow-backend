package com.careerflow.careerflow_backend.controller;

import com.careerflow.careerflow_backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    @GetMapping("/resume-analytics")
    public ResponseEntity<List<Map<String, Object>>> getResumeAnalytics() {
        return ResponseEntity.ok(dashboardService.getResumeAnalytics());
    }
}