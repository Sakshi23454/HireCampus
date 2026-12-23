package com.mgm.college_placement_backend.controller;

import com.mgm.college_placement_backend.dto.PortalDtos.StudentResumeResponseDTO;
import com.mgm.college_placement_backend.service.StudentResumeService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student")
public class StudentResumeController {

    private final StudentResumeService studentResumeService;

    public StudentResumeController(StudentResumeService studentResumeService) {
        this.studentResumeService = studentResumeService;
    }

    @PostMapping(
            value = "/resume",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<StudentResumeResponseDTO> uploadResume(
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        StudentResumeResponseDTO response =
                studentResumeService.uploadResume(
                        authentication.getName(),
                        file
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/resume")
    public ResponseEntity<StudentResumeResponseDTO> getResume(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                studentResumeService.getResume(authentication.getName())
        );
    }
}