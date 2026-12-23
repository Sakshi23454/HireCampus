
package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.entity.Application;
import com.mgm.college_placement_backend.entity.College;
import com.mgm.college_placement_backend.entity.Job;
import com.mgm.college_placement_backend.entity.Student;
import com.mgm.college_placement_backend.repository.AdminRepository;
import com.mgm.college_placement_backend.repository.ApplicationRepository;
import com.mgm.college_placement_backend.repository.CollegeRepository;
import com.mgm.college_placement_backend.repository.CompanyRepository;
import com.mgm.college_placement_backend.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class CollegeService {

    private final CollegeRepository collegeRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final AdminRepository adminRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;

    public CollegeService(
            CollegeRepository collegeRepository,
            StudentRepository studentRepository,
            CompanyRepository companyRepository,
            AdminRepository adminRepository,
            ApplicationRepository applicationRepository,
            PasswordEncoder passwordEncoder,
            EmailVerificationService emailVerificationService
    ) {
        this.collegeRepository = collegeRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.adminRepository = adminRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
    }

    // =====================================================
    // GET LOGGED-IN COLLEGE PROFILE
    // =====================================================

    @Transactional(readOnly = true)
    public CollegeResponseDTO getCollegeProfile(String email) {

        College college = getCollegeByEmail(email);

        return mapCollegeToResponse(college);
    }

    // =====================================================
    // GET STUDENTS OF LOGGED-IN COLLEGE
    // =====================================================

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getMyStudents(String email) {

        College college = getCollegeByEmail(email);

        return studentRepository.findByCollege_Id(college.getId())
                .stream()
                .map(this::mapStudentToResponse)
                .toList();
    }

    // =====================================================
    // ADD STUDENT TO LOGGED-IN COLLEGE
    // =====================================================

    @Transactional
    public StudentResponseDTO createStudent(
            String email,
            StudentSignupRequestDTO request
    ) {

        College college = getCollegeByEmail(email);

        // College can only add students to its own account.
        if (!college.getId().equals(request.getCollegeId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only add students to your own college"
            );
        }

        String studentEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check duplicate email across all account types.
        if (studentRepository.existsByEmail(studentEmail)
                || collegeRepository.existsByEmail(studentEmail)
                || companyRepository.existsByEmail(studentEmail)
                || adminRepository.existsByEmail(studentEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        // Check duplicate roll number.
        if (studentRepository.findByRollNumber(request.getRollNumber()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A student with this roll number already exists"
            );
        }

        Student student = new Student();

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(studentEmail);
        student.setPassword(passwordEncoder.encode(request.getPassword()));

        student.setCollege(college);
        student.setRollNumber(request.getRollNumber());
        student.setStream(request.getStream());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setPhone(request.getPhone());

        student.setIsEmailVerified(false);
        student.setRole("student");

        Student savedStudent = studentRepository.save(student);

        // Send email verification to the newly created student.
        emailVerificationService.sendVerification(savedStudent.getEmail());

        return mapStudentToResponse(savedStudent);
    }

    // =====================================================
    // GET HIRED STUDENTS OF LOGGED-IN COLLEGE
    // =====================================================

    @Transactional(readOnly = true)
    public List<CollegePlacementResponseDTO> getMyPlacements(String email) {

        College college = getCollegeByEmail(email);

        return applicationRepository
                .findByStudent_College_Id(college.getId())
                .stream()

                // Only show students whose application status is hired.
                .filter(application ->
                        "hired".equalsIgnoreCase(application.getStatus())
                )

                .map(this::mapApplicationToPlacementDTO)
                .toList();
    }

    // =====================================================
    // HELPER: FIND COLLEGE USING AUTHENTICATED EMAIL
    // =====================================================

    private College getCollegeByEmail(String email) {

        return collegeRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "College account not found"
        ));
    }

    // =====================================================
    // MAP COLLEGE ENTITY TO DTO
    // =====================================================

    private CollegeResponseDTO mapCollegeToResponse(College college) {

        CollegeResponseDTO response = new CollegeResponseDTO();

        response.setId(college.getId());
        response.setName(college.getName());
        response.setEmail(college.getEmail());
        response.setAddress(college.getAddress());
        response.setCity(college.getCity());
        response.setState(college.getState());
        response.setPhone(college.getPhone());
        response.setEstablishedYear(college.getEstablishedYear());
        response.setRole(college.getRole());
        response.setCreatedAt(college.getCreatedAt());

        return response;
    }

    // =====================================================
    // MAP STUDENT ENTITY TO DTO
    // =====================================================

    private StudentResponseDTO mapStudentToResponse(Student student) {

        StudentResponseDTO response = new StudentResponseDTO();

        response.setId(student.getId());
        response.setFirstName(student.getFirstName());
        response.setLastName(student.getLastName());
        response.setEmail(student.getEmail());
        response.setRollNumber(student.getRollNumber());
        response.setStream(student.getStream());
        response.setGraduationYear(student.getGraduationYear());
        response.setCgpa(student.getCgpa());
        response.setPhone(student.getPhone());

        if (student.getCollege() != null) {
            response.setCollegeId(student.getCollege().getId());
            response.setCollegeName(student.getCollege().getName());
        }

        response.setResumeUrl(student.getResumeUrl());
        response.setSkills(student.getSkills());
        response.setIsEmailVerified(student.getIsEmailVerified());
        response.setRole(student.getRole());
        response.setCreatedAt(student.getCreatedAt());

        return response;
    }

    // =====================================================
    // MAP APPLICATION ENTITY TO COLLEGE PLACEMENT DTO
    // =====================================================

    private CollegePlacementResponseDTO mapApplicationToPlacementDTO(
            Application application
    ) {

        Student student = application.getStudent();
        Job job = application.getJob();

        CollegePlacementResponseDTO response =
                new CollegePlacementResponseDTO();

        response.setStudentId(student.getId());

        response.setStudentName(
                student.getFirstName() + " " + student.getLastName()
        );

        response.setStudentEmail(student.getEmail());
        response.setRollNumber(student.getRollNumber());
        response.setStream(student.getStream());
        response.setGraduationYear(student.getGraduationYear());
        response.setCgpa(student.getCgpa());

        response.setCompanyName(job.getCompany().getName());
        response.setJobTitle(job.getTitle());

        response.setStatus(application.getStatus());
        response.setAppliedAt(application.getAppliedAt());

        return response;
    }
}
