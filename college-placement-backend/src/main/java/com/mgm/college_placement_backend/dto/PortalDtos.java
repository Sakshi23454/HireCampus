
package com.mgm.college_placement_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PortalDtos {

    // =====================================================
    // 1. AUTHENTICATION DTOs
    // =====================================================

    @Getter
    @Setter
    public static class LoginRequestDTO {

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        @NotBlank(message = "Role is required")
        @Pattern(
                regexp = "ADMIN|COLLEGE|COMPANY|STUDENT",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Invalid role"
        )
        private String role;
    }

    @Getter
    @Setter
    public static class LoginResponseDTO {

        private String token;
        private String message;
        private Long userId;
        private String name;
        private String email;
        private String role;
    }

    @Getter
    @Setter
    public static class SignupResponseDTO {

        private Long id;
        private String name;
        private String email;
        private String role;
        private String message;
    }


    // =====================================================
    // 2. ADMIN DTOs
    // =====================================================

    @Getter
    @Setter
    public static class AdminRequestDTO {

        @NotBlank(message = "Admin name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        private String password;
    }

    @Getter
    @Setter
    public static class AdminResponseDTO {

        private Long id;
        private String name;
        private String email;
        private String role;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    public static class AdminDashboardResponseDTO {

        private long totalColleges;
        private long totalCompanies;
        private long approvedCompanies;
        private long pendingCompanies;
        private long totalStudents;
        private long totalJobs;
        private long totalApplications;
        private long placedStudents;
    }


    // =====================================================
    // 3. COLLEGE DTOs
    // =====================================================

    @Getter
    @Setter
    public static class CollegeRequestDTO {

        @NotBlank(message = "College name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        private String password;

        @NotBlank(message = "Address is required")
        @Size(max = 500)
        private String address;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "State is required")
        private String state;

        @NotBlank(message = "Phone is required")
        private String phone;

        @NotNull(message = "Established year is required")
        @Min(value = 1800, message = "Invalid established year")
        private Integer establishedYear;
    }

    @Getter
    @Setter
    public static class CollegeUpdateRequestDTO {

        @NotBlank(message = "College name is required")
        private String name;

        @NotBlank(message = "Address is required")
        @Size(max = 500)
        private String address;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "State is required")
        private String state;

        @NotBlank(message = "Phone is required")
        private String phone;

        @NotNull(message = "Established year is required")
        @Min(value = 1800)
        private Integer establishedYear;
    }

    @Getter
    @Setter
    public static class CollegeResponseDTO {

        private Long id;
        private String name;
        private String email;
        private String address;
        private String city;
        private String state;
        private String phone;
        private Integer establishedYear;
        private String role;
        private LocalDateTime createdAt;
    }


    @Getter
    @Setter
    public static class CollegePlacementResponseDTO {

        private Long studentId;
        private String studentName;
        private String studentEmail;
        private String rollNumber;
        private String stream;
        private Integer graduationYear;
        private Double cgpa;

        private String companyName;
        private String jobTitle;

        private String status;
        private LocalDateTime appliedAt;
    }



    // =====================================================
    // 4. COMPANY DTOs
    // =====================================================

    @Getter
    @Setter
    public static class CompanyRequestDTO {

        @NotBlank(message = "Company name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        private String password;

        private String website;

        @NotBlank(message = "Industry is required")
        private String industry;

        @NotBlank(message = "Company size is required")
        private String size;

        private String description;
        private String address;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "State is required")
        private String state;

        private String phone;
    }

    @Getter
    @Setter
    public static class CompanyUpdateRequestDTO {

        @NotBlank(message = "Company name is required")
        private String name;

        private String website;

        @NotBlank(message = "Industry is required")
        private String industry;

        @NotBlank(message = "Company size is required")
        private String size;

        private String description;
        private String address;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "State is required")
        private String state;

        private String phone;
    }

    @Getter
    @Setter
    public static class CompanyApprovalRequestDTO {

        @NotNull(message = "Approval status is required")
        private Boolean isApproved;

//        public Boolean getIsApproved() {
//            return isApproved;
//        }
//
//        public void setIsApproved(Boolean isApproved) {
//            this.isApproved = isApproved;
//        }
    }

    @Getter
    @Setter
    public static class CompanyResponseDTO {

        private Long id;
        private String name;
        private String email;
        private String website;
        private String industry;
        private String size;
        private String description;
        private String address;
        private String city;
        private String state;
        private String phone;
        private Boolean isApproved;
        private String role;
        private LocalDateTime createdAt;
    }


    // =====================================================
    // 5. STUDENT DTOs
    // =====================================================

    @Getter
    @Setter
    public static class StudentSignupRequestDTO {

        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        private String password;

        @NotNull(message = "College ID is required")
        @Positive(message = "Invalid college ID")
        private Long collegeId;

        @NotBlank(message = "Roll number is required")
        private String rollNumber;

        @NotBlank(message = "Stream is required")
        private String stream;

        @NotNull(message = "Graduation year is required")
        @Min(value = 2000)
        private Integer graduationYear;

        @NotNull(message = "CGPA is required")
        @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
        @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
        private Double cgpa;

        @NotBlank(message = "Phone is required")
        private String phone;
    }

    @Getter
    @Setter
    public static class StudentUpdateRequestDTO {

        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @NotBlank(message = "Stream is required")
        private String stream;

        @NotNull(message = "Graduation year is required")
        @Min(value = 2000)
        private Integer graduationYear;

        @NotNull(message = "CGPA is required")
        @DecimalMin(value = "0.0")
        @DecimalMax(value = "10.0")
        private Double cgpa;

        @NotBlank(message = "Phone is required")
        private String phone;

        private List<String> skills;
    }

    @Getter
    @Setter
    public static class StudentResponseDTO {

        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String rollNumber;
        private String stream;
        private Integer graduationYear;
        private Double cgpa;
        private String phone;
        private Long collegeId;
        private String collegeName;
        private String resumeUrl;
        private List<String> skills;
        private Boolean isEmailVerified;
        private String role;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    public static class StudentResumeResponseDTO {

        private String message;
        private String resumeUrl;
    }


    // =====================================================
    // 6. SALARY DTO
    // =====================================================

    @Getter
    @Setter
    public static class SalaryDTO {

        @NotNull(message = "Minimum salary is required")
        @DecimalMin(value = "0.0")
        private Double min;

        @NotNull(message = "Maximum salary is required")
        @DecimalMin(value = "0.0")
        private Double max;

        private String currency = "INR";
    }


    // =====================================================
    // 7. JOB DTOs
    // =====================================================

    @Getter
    @Setter
    public static class JobRequestDTO {

        @NotBlank(message = "Job title is required")
        private String title;

        @NotBlank(message = "Job description is required")
        private String description;

        @NotNull(message = "Requirements are required")
        private List<String> requirements;

        @NotNull(message = "Skills are required")
        private List<String> skills;

        @NotBlank(message = "Location is required")
        private String location;

        @NotBlank(message = "Job type is required")
        private String jobType;

        @Valid
        @NotNull(message = "Salary details are required")
        private SalaryDTO salary;

        private List<Long> allowedCollegeIds;

        private List<String> allowedStreams;

        @NotNull(message = "Minimum CGPA is required")
        @DecimalMin(value = "0.0")
        @DecimalMax(value = "10.0")
        private Double minCGPA;

        @NotNull(message = "Application deadline is required")
        @Future(message = "Application deadline must be in the future")
        private LocalDateTime applicationDeadline;
    }

    @Getter
    @Setter
    public static class JobUpdateRequestDTO {

        private String title;
        private String description;
        private List<String> requirements;
        private List<String> skills;
        private String location;
        private String jobType;

        @Valid
        private SalaryDTO salary;

        private List<Long> allowedCollegeIds;
        private List<String> allowedStreams;

        @DecimalMin(value = "0.0")
        @DecimalMax(value = "10.0")
        private Double minCGPA;

        private LocalDateTime applicationDeadline;

        private Boolean isActive;
    }

    @Getter
    @Setter
    public static class JobResponseDTO {

        private Long id;
        private Long companyId;
        private String companyName;
        private String title;
        private String description;
        private List<String> requirements;
        private List<String> skills;
        private String location;
        private String jobType;
        private SalaryDTO salary;
        private List<Long> allowedCollegeIds;
        private List<String> allowedStreams;
        private Double minCGPA;
        private LocalDateTime applicationDeadline;
        private Boolean isActive;
        private LocalDateTime createdAt;
    }


    // =====================================================
    // 8. APPLICATION DTOs
    // =====================================================

    @Getter
    @Setter
    public static class ApplicationRequestDTO {

        @NotNull(message = "Job ID is required")
        @Positive(message = "Invalid job ID")
        private Long jobId;

        private String coverLetter;
    }

    @Getter
    @Setter
    public static class ApplicationStatusUpdateDTO {

        @NotBlank(message = "Application status is required")
        private String status;

        private String remarks;
    }

    @Getter
    @Setter
    public static class ApplicationResponseDTO {

        private Long id;

        private Long jobId;
        private String jobTitle;

        private Long studentId;
        private String studentName;
        private String studentEmail;

        private String companyName;

        private String status;
        private String coverLetter;

        private LocalDateTime appliedAt;
        private LocalDateTime statusUpdatedAt;
        private LocalDateTime createdAt;
    }


    // =====================================================
    // 9. EMAIL VERIFICATION DTOs
    // =====================================================

    @Getter
    @Setter
    public static class EmailVerificationRequestDTO {

        @NotBlank(message = "Verification token is required")
        private String token;
    }

    @Getter
    @Setter
    public static class EmailVerificationResponseDTO {

        private String message;
        private boolean verified;
    }


    // =====================================================
    // 10. FORGOT PASSWORD / RESET PASSWORD DTOs
    // =====================================================

    @Getter
    @Setter
    public static class ForgotPasswordRequestDTO {

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        private String email;
    }

    @Getter
    @Setter
    public static class ResetPasswordRequestDTO {

        @NotBlank(message = "Reset token is required")
        private String token;

        @NotBlank(message = "New password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        private String newPassword;

        @NotBlank(message = "Confirm password is required")
        private String confirmPassword;
    }

    @Getter
    @Setter
    public static class ChangePasswordRequestDTO {

        @NotBlank(message = "Current password is required")
        private String currentPassword;

        @NotBlank(message = "New password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        private String newPassword;

        @NotBlank(message = "Confirm password is required")
        private String confirmPassword;
    }

    @Getter
    @Setter
    public static class PasswordResetResponseDTO {

        private String message;
        private LocalDateTime expiresAt;
    }


    // =====================================================
    // 11. COMMON RESPONSE DTOs
    // =====================================================

    @Getter
    @Setter
    public static class MessageResponseDTO {

        private String message;
        private boolean success;
    }

    @Getter
    @Setter
    public static class ErrorResponseDTO {

        private String message;
        private int status;
        private LocalDateTime timestamp;
    }

    @Getter
    @Setter
    public static class SkillRequestDTO {

        @NotBlank(message = "Skill cannot be empty")
        @Size(max = 100, message = "Skill cannot exceed 100 characters")
        private String skill;
    }


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static  class ApiErrorResponse {

        private LocalDateTime timestamp;
        private int status;
        private String error;
        private String message;
        private String path;
        private Map<String, String> validationErrors;
    }

}
