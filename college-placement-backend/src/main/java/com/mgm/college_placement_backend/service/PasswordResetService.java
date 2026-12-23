package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.dto.PortalDtos.ForgotPasswordRequestDTO;
import com.mgm.college_placement_backend.dto.PortalDtos.ResetPasswordRequestDTO;
import com.mgm.college_placement_backend.entity.PasswordReset;
import com.mgm.college_placement_backend.repository.CollegeRepository;
import com.mgm.college_placement_backend.repository.CompanyRepository;
import com.mgm.college_placement_backend.repository.PasswordResetRepository;
import com.mgm.college_placement_backend.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final CollegeRepository collegeRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public PasswordResetService(
            StudentRepository studentRepository,
            CompanyRepository companyRepository,
            CollegeRepository collegeRepository,
            PasswordResetRepository passwordResetRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.collegeRepository = collegeRepository;
        this.passwordResetRepository = passwordResetRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase();
        String role = findAccountRole(email);

        // Same response whether the account exists or not.
        if (role == null) {
            return "If an account exists with this email, a password reset link has been sent.";
        }

        // Invalidate any previous reset token for this account.
        passwordResetRepository.deleteByEmailAndRole(email, role);

        String token = UUID.randomUUID().toString();

        PasswordReset passwordReset = new PasswordReset();
        passwordReset.setEmail(email);
        passwordReset.setToken(token);
        passwordReset.setRole(role);

        PasswordReset savedReset = passwordResetRepository.save(passwordReset);

        emailService.sendPasswordResetEmail(email, token);

        return "If an account exists with this email, a password reset link has been sent.";
    }

    @Transactional
    public String resetPassword(ResetPasswordRequestDTO request) {

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match.");
        }

        PasswordReset passwordReset = passwordResetRepository
                .findByToken(request.getToken())
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid or expired password reset token.")
                );

        if (passwordReset.getExpiresAt() == null
                || !passwordReset.getExpiresAt().isAfter(LocalDateTime.now())) {

            passwordResetRepository.delete(passwordReset);

            throw new IllegalArgumentException("Password reset link has expired.");
        }

        String email = passwordReset.getEmail();
        String role = passwordReset.getRole();

        String encodedPassword = passwordEncoder.encode(request.getNewPassword());

        switch (role.toUpperCase()) {

            case "STUDENT" -> {
                var student = studentRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Student account not found.")
                        );

                student.setPassword(encodedPassword);
                studentRepository.save(student);
            }

            case "COMPANY" -> {
                var company = companyRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Company account not found.")
                        );

                company.setPassword(encodedPassword);
                companyRepository.save(company);
            }

            case "COLLEGE" -> {
                var college = collegeRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new IllegalArgumentException("College account not found.")
                        );

                college.setPassword(encodedPassword);
                collegeRepository.save(college);
            }

            default -> throw new IllegalArgumentException(
                    "Password reset is not supported for this account role."
            );
        }

        // A reset token can be used only once.
        passwordResetRepository.delete(passwordReset);

        return "Password reset successfully. You can now log in with your new password.";
    }

    private String findAccountRole(String email) {

        if (studentRepository.findByEmail(email).isPresent()) {
            return "STUDENT";
        }

        if (companyRepository.findByEmail(email).isPresent()) {
            return "COMPANY";
        }

        if (collegeRepository.findByEmail(email).isPresent()) {
            return "COLLEGE";
        }

        // ADMIN is deliberately excluded.
        return null;
    }
}