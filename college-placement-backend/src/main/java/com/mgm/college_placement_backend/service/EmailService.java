package com.mgm.college_placement_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.reset-password-url:http://localhost:3000/reset-password}")
    private String resetPasswordUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationEmail(String email, String token) {

        String verificationLink =
                "http://localhost:8080/api/auth/verify-email?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Verify Your College Placement Portal Account");

        message.setText(
                "Hello,\n\n"
                        + "Thank you for registering.\n"
                        + "Please verify your email by clicking this link:\n\n"
                        + verificationLink
                        + "\n\nThis link expires in 24 hours."
        );

        mailSender.send(message);
    }

    public void sendPasswordResetEmail(String email, String token) {

        String resetLink = resetPasswordUrl + "?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Reset Your College Placement Portal Password");

        message.setText(
                "Hello,\n\n"
                        + "We received a request to reset your password.\n\n"
                        + "Click the link below to reset your password:\n\n"
                        + resetLink
                        + "\n\nThis link expires in 10 minutes.\n\n"
                        + "If you did not request a password reset, ignore this email."
        );

        mailSender.send(message);
    }
}