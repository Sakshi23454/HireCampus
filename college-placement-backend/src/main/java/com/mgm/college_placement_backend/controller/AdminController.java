
package com.mgm.college_placement_backend.controller;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.service.AdminAnalyticsService;
import com.mgm.college_placement_backend.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AdminAnalyticsService adminAnalyticsService;

    public AdminController(
            AdminService adminService,
            AdminAnalyticsService adminAnalyticsService
    ) {
        this.adminService = adminService;
        this.adminAnalyticsService = adminAnalyticsService;
    }

    // =====================================================
    // 1. ADMIN DASHBOARD ANALYTICS
    // =====================================================

    @GetMapping("/analytics")
    public ResponseEntity<AdminDashboardResponseDTO> getAnalytics() {

        AdminDashboardResponseDTO response =
                adminAnalyticsService.getDashboardAnalytics();

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // 2. COLLEGE MANAGEMENT
    // =====================================================

    @GetMapping("/colleges")
    public ResponseEntity<List<CollegeResponseDTO>> getAllColleges() {

        return ResponseEntity.ok(
                adminService.getAllColleges()
        );
    }

    @PostMapping("/colleges")
    public ResponseEntity<CollegeResponseDTO> createCollege(
            @Valid @RequestBody CollegeRequestDTO request
    ) {

        CollegeResponseDTO response =
                adminService.createCollege(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping("/colleges/{id}")
    public ResponseEntity<MessageResponseDTO> deleteCollege(
            @PathVariable Long id
    ) {

        adminService.deleteCollege(id);

        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("College deleted successfully");
        response.setSuccess(true);

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // 3. COMPANY MANAGEMENT
    // =====================================================

    @GetMapping("/companies")
    public ResponseEntity<List<CompanyResponseDTO>> getAllCompanies(
            @RequestParam(required = false) String filter
    ) {

        return ResponseEntity.ok(
                adminService.getAllCompanies(filter)
        );
    }

    @PostMapping("/companies")
    public ResponseEntity<CompanyResponseDTO> createCompany(
            @Valid @RequestBody CompanyRequestDTO request
    ) {

        CompanyResponseDTO response =
                adminService.createCompany(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Approve or reject company
    @PatchMapping("/companies/{id}/approval")
    public ResponseEntity<CompanyResponseDTO> updateCompanyApproval(
            @PathVariable Long id,
            @Valid @RequestBody CompanyApprovalRequestDTO request
    ) {

        CompanyResponseDTO response =
                adminService.updateCompanyApproval(
                        id,
                        request.getIsApproved()
                );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<MessageResponseDTO> deleteCompany(
            @PathVariable Long id
    ) {

        adminService.deleteCompany(id);

        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Company deleted successfully");
        response.setSuccess(true);

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // 4. STUDENT MANAGEMENT
    // =====================================================

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponseDTO>> getAllStudents() {

        return ResponseEntity.ok(
                adminService.getAllStudents()
        );
    }

    @PostMapping("/students")
    public ResponseEntity<StudentResponseDTO> createStudent(
            @Valid @RequestBody StudentSignupRequestDTO request
    ) {

        StudentResponseDTO response =
                adminService.createStudent(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                adminService.getStudentById(id)
        );
    }

    @PatchMapping("/students/{id}")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentUpdateRequestDTO request
    ) {

        return ResponseEntity.ok(
                adminService.updateStudent(id, request)
        );
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<MessageResponseDTO> deleteStudent(
            @PathVariable Long id
    ) {

        adminService.deleteStudent(id);

        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Student deleted successfully");
        response.setSuccess(true);

        return ResponseEntity.ok(response);
    }
}
