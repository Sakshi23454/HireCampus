
package com.mgm.college_placement_backend.controller;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // 1. Get logged-in student's profile
    @GetMapping("/profile")
    public ResponseEntity<StudentResponseDTO> getMyProfile(
            Authentication authentication
    ) {
        StudentResponseDTO response =
                studentService.getMyProfile(authentication.getName());

        return ResponseEntity.ok(response);
    }

    // 2. Update logged-in student's profile
    @PatchMapping("/profile")
    public ResponseEntity<StudentResponseDTO> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody StudentUpdateRequestDTO request
    ) {
        StudentResponseDTO response =
                studentService.updateMyProfile(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    // 3. Get jobs for which the student is eligible

    // 3. Search and filter eligible jobs
    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponseDTO>> getEligibleJobs(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String location
    ) {
        List<JobResponseDTO> response = studentService.getEligibleJobs(
                authentication.getName(),
                search,
                jobType,
                location
        );

        return ResponseEntity.ok(response);
    }


    // 4. Apply for a job
    @PostMapping("/applications")
    public ResponseEntity<ApplicationResponseDTO> applyForJob(
            Authentication authentication,
            @Valid @RequestBody ApplicationRequestDTO request
    ) {
        ApplicationResponseDTO response =
                studentService.applyForJob(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 5. Get logged-in student's applications
    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponseDTO>> getMyApplications(
            Authentication authentication
    ) {
        List<ApplicationResponseDTO> response =
                studentService.getMyApplications(authentication.getName());

        return ResponseEntity.ok(response);
    }


    // =====================================================
// 6. ADD SKILL
// =====================================================

    @PostMapping("/skills")
    public ResponseEntity<List<String>> addSkill(
            Authentication authentication,
            @Valid @RequestBody SkillRequestDTO request
    ) {
        List<String> response = studentService.addSkill(
                authentication.getName(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


// =====================================================
// 7. VIEW SKILLS
// =====================================================

    @GetMapping("/skills")
    public ResponseEntity<List<String>> getMySkills(
            Authentication authentication
    ) {
        List<String> response =
                studentService.getMySkills(authentication.getName());

        return ResponseEntity.ok(response);
    }


// =====================================================
// 8. DELETE SKILL
// =====================================================

    @DeleteMapping("/skills/{skill}")
    public ResponseEntity<List<String>> deleteSkill(
            Authentication authentication,
            @PathVariable String skill
    ) {
        List<String> response = studentService.deleteSkill(
                authentication.getName(),
                skill
        );

        return ResponseEntity.ok(response);
    }
}
