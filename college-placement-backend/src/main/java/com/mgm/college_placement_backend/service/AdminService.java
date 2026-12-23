package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.entity.College;
import com.mgm.college_placement_backend.entity.Company;
import com.mgm.college_placement_backend.entity.Student;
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
public class AdminService {

    private final CollegeRepository collegeRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            CollegeRepository collegeRepository,
            CompanyRepository companyRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.collegeRepository = collegeRepository;
        this.companyRepository = companyRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =====================================================
    // COLLEGE MANAGEMENT
    // =====================================================

    @Transactional(readOnly = true)
    public List<CollegeResponseDTO> getAllColleges() {
        return collegeRepository.findAll()
                .stream()
                .map(this::mapCollegeToResponse)
                .toList();
    }

    @Transactional
    public CollegeResponseDTO createCollege(CollegeRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (collegeRepository.existsByEmail(email)
                || companyRepository.existsByEmail(email)
                || studentRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        College college = new College();

        college.setName(request.getName().trim());
        college.setEmail(email);
        college.setPassword(passwordEncoder.encode(request.getPassword()));
        college.setAddress(request.getAddress());
        college.setCity(request.getCity());
        college.setState(request.getState());
        college.setPhone(request.getPhone());
        college.setEstablishedYear(request.getEstablishedYear());
        college.setRole("college");

        College savedCollege = collegeRepository.save(college);

        return mapCollegeToResponse(savedCollege);
    }

    @Transactional
    public void deleteCollege(Long collegeId) {

        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "College not found"
                ));

        collegeRepository.delete(college);
    }

    // =====================================================
    // COMPANY MANAGEMENT
    // =====================================================

    @Transactional(readOnly = true)
    public List<CompanyResponseDTO> getAllCompanies(String filter) {

        List<Company> companies;

        if (filter == null || filter.isBlank()) {
            companies = companyRepository.findAll();
        } else {
            switch (filter.trim().toLowerCase(Locale.ROOT)) {
                case "pending" ->
                        companies = companyRepository.findByIsApprovedFalse();

                case "approved" ->
                        companies = companyRepository.findByIsApprovedTrue();

                default -> throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid filter. Use pending or approved"
                );
            }
        }

        return companies.stream()
                .map(this::mapCompanyToResponse)
                .toList();
    }

    @Transactional
    public CompanyResponseDTO createCompany(CompanyRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (collegeRepository.existsByEmail(email)
                || companyRepository.existsByEmail(email)
                || studentRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        Company company = new Company();

        company.setName(request.getName().trim());
        company.setEmail(email);
        company.setPassword(passwordEncoder.encode(request.getPassword()));
        company.setWebsite(request.getWebsite());
        company.setIndustry(request.getIndustry());
        company.setSize(request.getSize());
        company.setDescription(request.getDescription());
        company.setAddress(request.getAddress());
        company.setCity(request.getCity());
        company.setState(request.getState());
        company.setPhone(request.getPhone());

        // Companies created directly by the admin are approved.
        company.setIsApproved(true);
        company.setRole("company");

        Company savedCompany = companyRepository.save(company);

        return mapCompanyToResponse(savedCompany);
    }

    @Transactional
    public CompanyResponseDTO updateCompanyApproval(
            Long companyId,
            Boolean isApproved
    ) {

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Company not found"
                ));

        company.setIsApproved(isApproved);

        Company savedCompany = companyRepository.save(company);

        return mapCompanyToResponse(savedCompany);
    }

    @Transactional
    public void deleteCompany(Long companyId) {

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Company not found"
                ));

        companyRepository.delete(company);
    }

    // =====================================================
    // STUDENT MANAGEMENT
    // =====================================================

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(this::mapStudentToResponse)
                .toList();
    }

    @Transactional
    public StudentResponseDTO createStudent(StudentSignupRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (collegeRepository.existsByEmail(email)
                || companyRepository.existsByEmail(email)
                || studentRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        College college = collegeRepository.findById(request.getCollegeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "College not found"
                ));

        Student student = new Student();

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(email);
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

        return mapStudentToResponse(savedStudent);
    }

    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentById(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));

        return mapStudentToResponse(student);
    }

    @Transactional
    public StudentResponseDTO updateStudent(
            Long studentId,
            StudentUpdateRequestDTO request
    ) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setStream(request.getStream());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setPhone(request.getPhone());
        student.setSkills(request.getSkills());

        Student updatedStudent = studentRepository.save(student);

        return mapStudentToResponse(updatedStudent);
    }

    @Transactional
    public void deleteStudent(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));

        studentRepository.delete(student);
    }

    // =====================================================
    // ENTITY TO RESPONSE DTO MAPPERS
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

    private CompanyResponseDTO mapCompanyToResponse(Company company) {

        CompanyResponseDTO response = new CompanyResponseDTO();

        response.setId(company.getId());
        response.setName(company.getName());
        response.setEmail(company.getEmail());
        response.setWebsite(company.getWebsite());
        response.setIndustry(company.getIndustry());
        response.setSize(company.getSize());
        response.setDescription(company.getDescription());
        response.setAddress(company.getAddress());
        response.setCity(company.getCity());
        response.setState(company.getState());
        response.setPhone(company.getPhone());
        response.setIsApproved(company.getIsApproved());
        response.setRole(company.getRole());
        response.setCreatedAt(company.getCreatedAt());

        return response;
    }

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
}