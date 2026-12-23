
package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.entity.*;
import com.mgm.college_placement_backend.repository.*;
import com.mgm.college_placement_backend.security.JwtService;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AdminRepository adminRepository;
    private final CollegeRepository collegeRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;

    private final EmailVerificationService emailVerificationService;

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AdminRepository adminRepository,
            CollegeRepository collegeRepository,
            CompanyRepository companyRepository,
            StudentRepository studentRepository,
            EmailVerificationService emailVerificationService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.adminRepository = adminRepository;
        this.collegeRepository = collegeRepository;
        this.companyRepository = companyRepository;
        this.studentRepository = studentRepository;
        this.emailVerificationService = emailVerificationService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // =====================================================
    // LOGIN - ADMIN / COLLEGE / COMPANY / STUDENT
    // =====================================================

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase();
        String role = request.getRole().trim().toUpperCase();

        String storedPassword;
        String name;
        Long userId;

        switch (role) {

            case "ADMIN" -> {

                Admin admin = adminRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Invalid email or password"
                                )
                        );

                storedPassword = admin.getPassword();
                name = admin.getName();
                userId = admin.getId();
            }

            case "COLLEGE" -> {

                College college = collegeRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Invalid email or password"
                                )
                        );

                storedPassword = college.getPassword();
                name = college.getName();
                userId = college.getId();
            }

            case "COMPANY" -> {

                Company company = companyRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Invalid email or password"
                                )
                        );

                storedPassword = company.getPassword();
                name = company.getName();
                userId = company.getId();

                if (!Boolean.TRUE.equals(company.getIsApproved())) {
                    throw new BadCredentialsException(
                            "Company account is awaiting admin approval"
                    );
                }
            }

            case "STUDENT" -> {

                Student student = studentRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Invalid email or password"
                                )
                        );

                storedPassword = student.getPassword();

                name = student.getFirstName()
                        + " " + student.getLastName();

                userId = student.getId();

                if (!Boolean.TRUE.equals(student.getIsEmailVerified())) {
                    throw new BadCredentialsException(
                            "Please verify your email before logging in"
                    );
                }
            }

            default -> throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                storedPassword
        )) {
            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(email, role);

        LoginResponseDTO response = new LoginResponseDTO();

        response.setToken(token);
        response.setMessage("Login successful");
        response.setUserId(userId);
        response.setName(name);
        response.setEmail(email);
        response.setRole(role);

        return response;
    }

    // =====================================================
    // COMMON EMAIL DUPLICATE CHECK
    // =====================================================

    private void checkEmailExists(String email) {

        if (adminRepository.existsByEmail(email)
                || collegeRepository.existsByEmail(email)
                || companyRepository.existsByEmail(email)
                || studentRepository.existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }
    }

    // =====================================================
    // STUDENT REGISTRATION + EMAIL VERIFICATION
    // =====================================================

    @Transactional
    public SignupResponseDTO registerStudent(
            StudentSignupRequestDTO request
    ) {

        String email = request.getEmail().trim().toLowerCase();

        checkEmailExists(email);

        College college = collegeRepository.findById(
                request.getCollegeId()
        ).orElseThrow(() ->
                new IllegalArgumentException("College not found")
        );

        Student student = new Student();

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(email);

        student.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        student.setCollege(college);
        student.setRollNumber(request.getRollNumber());
        student.setStream(request.getStream());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setPhone(request.getPhone());

        // Student must verify email before login.
        student.setIsEmailVerified(false);

        // Save student in database.
        Student savedStudent = studentRepository.save(student);

        // Generate and send verification email.
        emailVerificationService.sendVerification(
                savedStudent.getEmail()
        );

        SignupResponseDTO response = new SignupResponseDTO();

        response.setId(savedStudent.getId());

        response.setName(
                savedStudent.getFirstName()
                        + " " + savedStudent.getLastName()
        );

        response.setEmail(savedStudent.getEmail());
        response.setRole("STUDENT");

        response.setMessage(
                "Registration successful. Please check your email to verify your account."
        );

        return response;
    }

    // =====================================================
    // COMPANY REGISTRATION
    // =====================================================

    @Transactional
    public SignupResponseDTO registerCompany(
            CompanyRequestDTO request
    ) {

        String email = request.getEmail().trim().toLowerCase();

        checkEmailExists(email);

        Company company = new Company();

        company.setName(request.getName());
        company.setEmail(email);

        company.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        company.setWebsite(request.getWebsite());
        company.setIndustry(request.getIndustry());
        company.setSize(request.getSize());
        company.setDescription(request.getDescription());
        company.setAddress(request.getAddress());
        company.setCity(request.getCity());
        company.setState(request.getState());
        company.setPhone(request.getPhone());

        // Company requires Admin approval.
        company.setIsApproved(false);

        Company savedCompany = companyRepository.save(company);

        SignupResponseDTO response = new SignupResponseDTO();

        response.setId(savedCompany.getId());
        response.setName(savedCompany.getName());
        response.setEmail(savedCompany.getEmail());
        response.setRole("COMPANY");

        response.setMessage(
                "Company registration successful. Awaiting admin approval."
        );

        return response;
    }

    // =====================================================
    // COLLEGE REGISTRATION
    // =====================================================

    @Transactional
    public SignupResponseDTO registerCollege(
            CollegeRequestDTO request
    ) {

        String email = request.getEmail().trim().toLowerCase();

        checkEmailExists(email);

        College college = new College();

        college.setName(request.getName());
        college.setEmail(email);

        college.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        college.setAddress(request.getAddress());
        college.setCity(request.getCity());
        college.setState(request.getState());
        college.setPhone(request.getPhone());
        college.setEstablishedYear(request.getEstablishedYear());

        College savedCollege = collegeRepository.save(college);

        SignupResponseDTO response = new SignupResponseDTO();

        response.setId(savedCollege.getId());
        response.setName(savedCollege.getName());
        response.setEmail(savedCollege.getEmail());
        response.setRole("COLLEGE");
        response.setMessage("College registration successful");

        return response;
    }
}
