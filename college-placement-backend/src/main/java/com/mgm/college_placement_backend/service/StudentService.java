
package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.entity.Application;
import com.mgm.college_placement_backend.entity.College;
import com.mgm.college_placement_backend.entity.Job;
import com.mgm.college_placement_backend.entity.Salary;
import com.mgm.college_placement_backend.entity.Student;
import com.mgm.college_placement_backend.repository.ApplicationRepository;
import com.mgm.college_placement_backend.repository.JobRepository;
import com.mgm.college_placement_backend.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public StudentService(
            StudentRepository studentRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository
    ) {
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }


    // =====================================================
    // 1. GET STUDENT PROFILE
    // =====================================================

    @Transactional(readOnly = true)
    public StudentResponseDTO getMyProfile(String email) {

        Student student = getStudentByEmail(email);

        return mapStudentToDTO(student);
    }


    // =====================================================
    // 2. UPDATE STUDENT PROFILE
    // =====================================================

    public StudentResponseDTO updateMyProfile(
            String email,
            StudentUpdateRequestDTO request
    ) {

        Student student = getStudentByEmail(email);

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setStream(request.getStream());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setPhone(request.getPhone());

        if (request.getSkills() != null) {
            student.setSkills(request.getSkills());
        }

        Student updatedStudent = studentRepository.save(student);

        return mapStudentToDTO(updatedStudent);
    }


    // =====================================================
    // 3. GET ELIGIBLE JOBS
    // =====================================================


// =====================================================
// 3. GET ELIGIBLE JOBS WITH SEARCH AND FILTERS
// =====================================================

    // Existing method: keeps compatibility with previous calls.
    @Transactional(readOnly = true)
    public List<JobResponseDTO> getEligibleJobs(String email) {
        return getEligibleJobs(email, null, null, null);
    }

    // New method: search and filter eligible jobs.
    @Transactional(readOnly = true)
    public List<JobResponseDTO> getEligibleJobs(
            String email,
            String search,
            String jobType,
            String location
    ) {
        Student student = getStudentByEmail(email);

        if (!Boolean.TRUE.equals(student.getIsEmailVerified())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Please verify your email before viewing jobs"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        String searchValue = normalize(search);
        String jobTypeValue = normalize(jobType);
        String locationValue = normalize(location);

        return jobRepository.findAll()
                .stream()

                // Apply existing student eligibility rules.
                .filter(job -> isEligible(student, job, now))

                // Search title, location or skills.
                .filter(job -> searchValue == null
                        || matchesSearch(job, searchValue))

                // Filter by job type.
                .filter(job -> jobTypeValue == null
                        || containsIgnoreCase(job.getJobType(), jobTypeValue))

                // Filter by location.
                .filter(job -> locationValue == null
                        || containsIgnoreCase(job.getLocation(), locationValue))

                .map(this::mapJobToDTO)
                .toList();
    }


// =====================================================
// HELPER: NORMALIZE SEARCH INPUT
// =====================================================

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }


// =====================================================
// HELPER: MATCH TITLE, LOCATION OR SKILLS
// =====================================================

    private boolean matchesSearch(Job job, String search) {

        // Search in job title.
        if (containsIgnoreCase(job.getTitle(), search)) {
            return true;
        }

        // Search in job location.
        if (containsIgnoreCase(job.getLocation(), search)) {
            return true;
        }

        // Search in job skills.
        return job.getSkills() != null
                && job.getSkills()
                .stream()
                .anyMatch(skill ->
                        containsIgnoreCase(skill, search)
                );
    }


// =====================================================
// HELPER: CASE-INSENSITIVE TEXT MATCH
// =====================================================

    private boolean containsIgnoreCase(String value, String search) {

        return value != null
                && value.toLowerCase(Locale.ROOT).contains(search);
    }


    // =====================================================
    // 4. APPLY FOR A JOB
    // =====================================================

    public ApplicationResponseDTO applyForJob(
            String email,
            ApplicationRequestDTO request
    ) {

        Student student = getStudentByEmail(email);

        if (!Boolean.TRUE.equals(student.getIsEmailVerified())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Please verify your email before applying for jobs"
            );
        }

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));

        if (!isEligible(student, job, LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not eligible to apply for this job"
            );
        }

        boolean alreadyApplied = applicationRepository
                .findByStudent_IdAndJob_Id(
                        student.getId(),
                        job.getId()
                )
                .isPresent();

        if (alreadyApplied) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied for this job"
            );
        }

        Application application = new Application();

        application.setStudent(student);
        application.setJob(job);
        application.setStatus("applied");
        application.setCoverLetter(request.getCoverLetter());
        application.setAppliedAt(LocalDateTime.now());
        application.setStatusUpdatedAt(LocalDateTime.now());

        Application savedApplication =
                applicationRepository.save(application);

        return mapApplicationToDTO(savedApplication);
    }


    // =====================================================
    // 5. GET MY APPLICATIONS
    // =====================================================

    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getMyApplications(String email) {

        Student student = getStudentByEmail(email);

        return applicationRepository.findByStudent_Id(student.getId())
                .stream()
                .map(this::mapApplicationToDTO)
                .toList();
    }


    // =====================================================
    // 6. CHECK JOB ELIGIBILITY
    // =====================================================

    private boolean isEligible(
            Student student,
            Job job,
            LocalDateTime now
    ) {

        // Job must be active.
        if (!Boolean.TRUE.equals(job.getIsActive())) {
            return false;
        }

        // Job deadline must not have passed.
        if (job.getApplicationDeadline() == null
                || job.getApplicationDeadline().isBefore(now)) {
            return false;
        }

        // Student CGPA must meet the minimum CGPA.
        if (student.getCgpa() == null
                || job.getMinCGPA() == null
                || student.getCgpa() < job.getMinCGPA()) {
            return false;
        }

        // Check allowed colleges.
        if (job.getAllowedColleges() != null
                && !job.getAllowedColleges().isEmpty()) {

            boolean collegeAllowed = job.getAllowedColleges()
                    .stream()
                    .anyMatch(college ->
                            college.getId().equals(student.getCollege().getId())
                    );

            if (!collegeAllowed) {
                return false;
            }
        }

        // Check allowed streams.
        if (job.getAllowedStreams() != null
                && !job.getAllowedStreams().isEmpty()) {

            boolean streamAllowed = job.getAllowedStreams()
                    .stream()
                    .anyMatch(stream ->
                            stream.equalsIgnoreCase(student.getStream())
                    );

            if (!streamAllowed) {
                return false;
            }
        }

        return true;
    }


    // =====================================================
    // 7. FIND STUDENT BY EMAIL
    // =====================================================

    private Student getStudentByEmail(String email) {

        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student account not found"
                ));
    }




    // =====================================================
// 11. ADD SKILL
// =====================================================

    public List<String> addSkill(
            String email,
            SkillRequestDTO request
    ) {
        Student student = getStudentByEmail(email);

        String newSkill = request.getSkill().trim();

        List<String> skills = student.getSkills() != null
                ? new ArrayList<>(student.getSkills())
                : new ArrayList<>();

        // Prevent duplicate skills (case-insensitive).
        boolean alreadyExists = skills.stream()
                .anyMatch(skill -> skill.equalsIgnoreCase(newSkill));

        if (alreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Skill already exists"
            );
        }

        skills.add(newSkill);

        student.setSkills(skills);
        studentRepository.save(student);

        return new ArrayList<>(skills);
    }


// =====================================================
// 12. VIEW SKILLS
// =====================================================

    @Transactional(readOnly = true)
    public List<String> getMySkills(String email) {

        Student student = getStudentByEmail(email);

        return student.getSkills() != null
                ? new ArrayList<>(student.getSkills())
                : new ArrayList<>();
    }


// =====================================================
// 13. DELETE SKILL
// =====================================================

    public List<String> deleteSkill(
            String email,
            String skill
    ) {
        Student student = getStudentByEmail(email);

        String skillToDelete = skill.trim();

        List<String> skills = student.getSkills() != null
                ? new ArrayList<>(student.getSkills())
                : new ArrayList<>();

        boolean removed = skills.removeIf(
                existingSkill -> existingSkill.equalsIgnoreCase(skillToDelete)
        );

        if (!removed) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Skill not found"
            );
        }

        student.setSkills(skills);
        studentRepository.save(student);

        return new ArrayList<>(skills);
    }




    // =====================================================
    // 8. STUDENT ENTITY TO DTO
    // =====================================================

    private StudentResponseDTO mapStudentToDTO(Student student) {

        StudentResponseDTO dto = new StudentResponseDTO();

        dto.setId(student.getId());
        dto.setFirstName(student.getFirstName());
        dto.setLastName(student.getLastName());
        dto.setEmail(student.getEmail());
        dto.setRollNumber(student.getRollNumber());
        dto.setStream(student.getStream());
        dto.setGraduationYear(student.getGraduationYear());
        dto.setCgpa(student.getCgpa());
        dto.setPhone(student.getPhone());

        if (student.getCollege() != null) {
            dto.setCollegeId(student.getCollege().getId());
            dto.setCollegeName(student.getCollege().getName());
        }

        dto.setResumeUrl(student.getResumeUrl());

        dto.setSkills(
                student.getSkills() != null
                        ? new ArrayList<>(student.getSkills())
                        : new ArrayList<>()
        );

        dto.setIsEmailVerified(student.getIsEmailVerified());
        dto.setRole(student.getRole());
        dto.setCreatedAt(student.getCreatedAt());

        return dto;
    }


    // =====================================================
    // 9. JOB ENTITY TO DTO
    // =====================================================

    private JobResponseDTO mapJobToDTO(Job job) {

        JobResponseDTO dto = new JobResponseDTO();

        dto.setId(job.getId());
        dto.setCompanyId(job.getCompany().getId());
        dto.setCompanyName(job.getCompany().getName());

        dto.setTitle(job.getTitle());
        dto.setDescription(job.getDescription());
        dto.setRequirements(job.getRequirements());
        dto.setSkills(job.getSkills());
        dto.setLocation(job.getLocation());
        dto.setJobType(job.getJobType());

        if (job.getSalary() != null) {

            SalaryDTO salaryDTO = new SalaryDTO();

            salaryDTO.setMin(job.getSalary().getMin());
            salaryDTO.setMax(job.getSalary().getMax());
            salaryDTO.setCurrency(job.getSalary().getCurrency());

            dto.setSalary(salaryDTO);
        }

        if (job.getAllowedColleges() != null) {
            dto.setAllowedCollegeIds(
                    job.getAllowedColleges()
                            .stream()
                            .map(College::getId)
                            .toList()
            );
        }

        dto.setAllowedStreams(job.getAllowedStreams());
        dto.setMinCGPA(job.getMinCGPA());
        dto.setApplicationDeadline(job.getApplicationDeadline());
        dto.setIsActive(job.getIsActive());
        dto.setCreatedAt(job.getCreatedAt());

        return dto;
    }


    // =====================================================
    // 10. APPLICATION ENTITY TO DTO
    // =====================================================

    private ApplicationResponseDTO mapApplicationToDTO(
            Application application
    ) {

        ApplicationResponseDTO dto = new ApplicationResponseDTO();

        Job job = application.getJob();
        Student student = application.getStudent();

        dto.setId(application.getId());

        dto.setJobId(job.getId());
        dto.setJobTitle(job.getTitle());

        dto.setStudentId(student.getId());
        dto.setStudentName(
                student.getFirstName() + " " + student.getLastName()
        );
        dto.setStudentEmail(student.getEmail());

        dto.setCompanyName(job.getCompany().getName());

        dto.setStatus(application.getStatus());
        dto.setCoverLetter(application.getCoverLetter());
        dto.setAppliedAt(application.getAppliedAt());
        dto.setStatusUpdatedAt(application.getStatusUpdatedAt());
        dto.setCreatedAt(application.getCreatedAt());

        return dto;
    }



}
