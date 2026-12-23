
package com.mgm.college_placement_backend.controller;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.service.CompanyService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/company")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }


    // =====================================================
    // 1. GET COMPANY PROFILE
    // GET /api/company/profile
    // =====================================================

    @GetMapping("/profile")
    public ResponseEntity<CompanyResponseDTO> getProfile(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                companyService.getCompanyProfile(authentication.getName())
        );
    }


    // =====================================================
    // 2. UPDATE COMPANY PROFILE
    // PATCH /api/company/profile
    // =====================================================

    @PatchMapping("/profile")
    public ResponseEntity<CompanyResponseDTO> updateProfile(
            Authentication authentication,
            @Valid @RequestBody CompanyUpdateRequestDTO request
    ) {

        return ResponseEntity.ok(
                companyService.updateCompanyProfile(
                        authentication.getName(),
                        request
                )
        );
    }


    // =====================================================
    // 3. CREATE JOB
    // POST /api/company/jobs
    // =====================================================

    @PostMapping("/jobs")
    public ResponseEntity<JobResponseDTO> createJob(
            Authentication authentication,
            @Valid @RequestBody JobRequestDTO request
    ) {

        JobResponseDTO response = companyService.createJob(
                authentication.getName(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/applications/{applicationId}/resume")
    public ResponseEntity<?> getStudentResume(
            @PathVariable Long applicationId,
            Authentication authentication
    ) {
        String resumeUrl = companyService.getStudentResume(
                applicationId,
                authentication.getName()
        );

        return ResponseEntity.ok(
                java.util.Map.of("resumeUrl", resumeUrl)
        );
    }

    // =====================================================
    // 4. GET ALL COMPANY JOBS
    // GET /api/company/jobs
    // =====================================================

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponseDTO>> getMyJobs(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                companyService.getMyJobs(authentication.getName())
        );
    }


    // =====================================================
    // 5. GET SINGLE JOB
    // GET /api/company/jobs/{id}
    // =====================================================

    @GetMapping("/jobs/{id}")
    public ResponseEntity<JobResponseDTO> getJobById(
            Authentication authentication,
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                companyService.getMyJobById(
                        authentication.getName(),
                        id
                )
        );
    }


    // =====================================================
    // 6. UPDATE JOB
    // PATCH /api/company/jobs/{id}
    // =====================================================

    @PatchMapping("/jobs/{id}")
    public ResponseEntity<JobResponseDTO> updateJob(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody JobUpdateRequestDTO request
    ) {

        return ResponseEntity.ok(
                companyService.updateJob(
                        authentication.getName(),
                        id,
                        request
                )
        );
    }


    // =====================================================
    // 7. DELETE JOB
    // DELETE /api/company/jobs/{id}
    // =====================================================

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<MessageResponseDTO> deleteJob(
            Authentication authentication,
            @PathVariable Long id
    ) {

        companyService.deleteJob(authentication.getName(), id);

        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Job deleted successfully");
        response.setSuccess(true);

        return ResponseEntity.ok(response);
    }


    // =====================================================
    // 8. GET COMPANY APPLICATIONS
    // GET /api/company/applications
    // =====================================================

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponseDTO>> getMyApplications(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                companyService.getMyApplications(authentication.getName())
        );
    }


    // =====================================================
    // 9. UPDATE APPLICATION STATUS
    // PATCH /api/company/applications/{id}/status
    // =====================================================

    @PatchMapping("/applications/{id}/status")
    public ResponseEntity<ApplicationResponseDTO> updateApplicationStatus(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateDTO request
    ) {

        return ResponseEntity.ok(
                companyService.updateApplicationStatus(
                        authentication.getName(),
                        id,
                        request
                )
        );
    }
}
