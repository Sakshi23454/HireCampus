package com.mgm.college_placement_backend.controller;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.service.AuthService;
import com.mgm.college_placement_backend.service.EmailVerificationService;
import com.mgm.college_placement_backend.service.PasswordResetService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;

    public AuthController(
            AuthService authService,
            EmailVerificationService emailVerificationService,
            PasswordResetService passwordResetService
    ) {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request
    ) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/student-signup")
    public ResponseEntity<SignupResponseDTO> studentSignup(
            @Valid @RequestBody StudentSignupRequestDTO request
    ) {
        SignupResponseDTO response = authService.registerStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        return ResponseEntity.ok(emailVerificationService.verifyEmail(token));
    }

    @PostMapping("/company-signup")
    public ResponseEntity<SignupResponseDTO> companySignup(
            @Valid @RequestBody CompanyRequestDTO request
    ) {
        SignupResponseDTO response = authService.registerCompany(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/college-signup")
    public ResponseEntity<SignupResponseDTO> collegeSignup(
            @Valid @RequestBody CollegeRequestDTO request
    ) {
        SignupResponseDTO response = authService.registerCollege(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Forgot password
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDTO request
    ) {
        return ResponseEntity.ok(
                passwordResetService.forgotPassword(request)
        );
    }

    // Reset password
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDTO request
    ) {
        return ResponseEntity.ok(
                passwordResetService.resetPassword(request)
        );
    }
}