package com.careerflow.careerflow_backend.controller;

import com.careerflow.careerflow_backend.dto.ResumeRequest;
import com.careerflow.careerflow_backend.entity.ResumeVersion;
import com.careerflow.careerflow_backend.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @GetMapping
    public ResponseEntity<List<ResumeVersion>> getAll() {
        return ResponseEntity.ok(resumeService.getAllResumes());
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ResumeVersion> create(
            @RequestParam("versionName") String versionName,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) throws IOException {
        return ResponseEntity.ok(resumeService.createResume(versionName, description, file));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<ResumeVersion> activate(@PathVariable Long id) {
        return ResponseEntity.ok(resumeService.activateResume(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResumeVersion> update(
            @PathVariable Long id,
            @RequestBody ResumeRequest request) {
        return ResponseEntity.ok(resumeService.updateResume(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        resumeService.deleteResume(id);
        return ResponseEntity.ok("Resume deleted successfully");
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        ResumeVersion resume = resumeService.getResumeById(id);
        if (resume.getFileData() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header("Content-Disposition",
                        "attachment; filename=\"" + resume.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(resume.getFileType()))
                .body(resume.getFileData());
    }
}