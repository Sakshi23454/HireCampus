
package com.mgm.college_placement_backend.controller;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.service.CollegeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/college")
public class CollegeController {

    private final CollegeService collegeService;

    public CollegeController(CollegeService collegeService) {
        this.collegeService = collegeService;
    }

    // =====================================================
    // GET COLLEGE PROFILE
    // =====================================================

    @GetMapping("/profile")
    public ResponseEntity<CollegeResponseDTO> getProfile(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                collegeService.getCollegeProfile(authentication.getName())
        );
    }

    // =====================================================
    // GET ALL STUDENTS OF LOGGED-IN COLLEGE
    // =====================================================

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponseDTO>> getMyStudents(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                collegeService.getMyStudents(authentication.getName())
        );
    }

    // =====================================================
    // ADD STUDENT TO LOGGED-IN COLLEGE
    // =====================================================

    @PostMapping("/students")
    public ResponseEntity<StudentResponseDTO> createStudent(
            Authentication authentication,
            @Valid @RequestBody StudentSignupRequestDTO request
    ) {

        StudentResponseDTO response =
                collegeService.createStudent(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // GET PLACEMENTS OF LOGGED-IN COLLEGE
    // =====================================================



    @GetMapping("/placements")
    public ResponseEntity<List<CollegePlacementResponseDTO>> getMyPlacements(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                collegeService.getMyPlacements(authentication.getName())
        );
    }
}
