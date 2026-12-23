package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.entity.EmailVerification;
import com.mgm.college_placement_backend.entity.Student;
import com.mgm.college_placement_backend.repository.EmailVerificationRepository;
import com.mgm.college_placement_backend.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class EmailVerificationService {

    private final EmailVerificationRepository verificationRepository;
    private final StudentRepository studentRepository;
    private final EmailService emailService;

    public EmailVerificationService(
            EmailVerificationRepository verificationRepository,
            StudentRepository studentRepository,
            EmailService emailService
    ) {
        this.verificationRepository = verificationRepository;
        this.studentRepository = studentRepository;
        this.emailService = emailService;
    }

    @Transactional
    public void sendVerification(String email) {

        String token = UUID.randomUUID().toString();

        verificationRepository.deleteByEmail(email);

        EmailVerification verification = new EmailVerification();

        verification.setEmail(email);
        verification.setToken(token);

        // Your entity's @PrePersist sets expiry to 24 hours.
        verificationRepository.save(verification);

        emailService.sendVerificationEmail(email, token);
    }

    @Transactional
    public String verifyEmail(String token) {

        EmailVerification verification =
                verificationRepository.findByToken(token)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid verification token"
                                )
                        );

        if (!verification.getExpiresAt()
                .isAfter(LocalDateTime.now())) {

            verificationRepository.delete(verification);

            throw new IllegalArgumentException(
                    "Verification link has expired"
            );
        }

        Student student = studentRepository
                .findByEmail(verification.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student account not found"
                        )
                );

        student.setIsEmailVerified(true);

        studentRepository.save(student);

        verificationRepository.delete(verification);

        return "Email verified successfully. You can now log in.";
    }
}