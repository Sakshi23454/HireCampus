
package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.dto.PortalDtos.*;
import com.mgm.college_placement_backend.entity.*;
import com.mgm.college_placement_backend.repository.ApplicationRepository;
import com.mgm.college_placement_backend.repository.CollegeRepository;
import com.mgm.college_placement_backend.repository.CompanyRepository;
import com.mgm.college_placement_backend.repository.JobRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final CollegeRepository collegeRepository;
    private final ApplicationRepository applicationRepository;

    public CompanyService(
            CompanyRepository companyRepository,
            JobRepository jobRepository,
            CollegeRepository collegeRepository,
            ApplicationRepository applicationRepository
    ) {
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.collegeRepository = collegeRepository;
        this.applicationRepository = applicationRepository;
    }

    // =====================================================
    // 1. GET COMPANY PROFILE
    // =====================================================

    public CompanyResponseDTO getCompanyProfile(String email) {

        Company company = getCompanyByEmail(email);

        return mapCompanyToDTO(company);
    }


    @Transactional(readOnly = true)
    public String getStudentResume(Long applicationId, String companyEmail) {

        Company company = companyRepository.findByEmail(companyEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Company account not found.")
                );

        Application application = applicationRepository
                .findByIdAndJob_Company_Id(applicationId, company.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found or you are not authorized to view it."
                        )
                );

        Student student = application.getStudent();

        if (student.getResumeUrl() == null || student.getResumeUrl().isBlank()) {
            throw new IllegalArgumentException(
                    "This student has not uploaded a resume."
            );
        }

        return student.getResumeUrl();
    }


    // =====================================================
    // 2. UPDATE COMPANY PROFILE
    // =====================================================

    public CompanyResponseDTO updateCompanyProfile(
            String email,
            CompanyUpdateRequestDTO request
    ) {

        Company company = getCompanyByEmail(email);

        company.setName(request.getName());
        company.setWebsite(request.getWebsite());
        company.setIndustry(request.getIndustry());
        company.setSize(request.getSize());
        company.setDescription(request.getDescription());
        company.setAddress(request.getAddress());
        company.setCity(request.getCity());
        company.setState(request.getState());
        company.setPhone(request.getPhone());

        return mapCompanyToDTO(companyRepository.save(company));
    }


    // =====================================================
    // 3. CREATE JOB
    // =====================================================

    public JobResponseDTO createJob(
            String email,
            JobRequestDTO request
    ) {

        Company company = getApprovedCompanyByEmail(email);

        if (request.getSalary().getMin() > request.getSalary().getMax()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum salary cannot exceed maximum salary"
            );
        }

        Job job = new Job();

        job.setCompany(company);
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setSkills(request.getSkills());
        job.setLocation(request.getLocation());
        job.setJobType(request.getJobType());

        Salary salary = new Salary();
        salary.setMin(request.getSalary().getMin());
        salary.setMax(request.getSalary().getMax());
        salary.setCurrency(
                request.getSalary().getCurrency() != null
                        ? request.getSalary().getCurrency()
                        : "INR"
        );

        job.setSalary(salary);

        List<College> colleges = new ArrayList<>();

        if (request.getAllowedCollegeIds() != null
                && !request.getAllowedCollegeIds().isEmpty()) {

            colleges = collegeRepository.findAllById(
                    request.getAllowedCollegeIds()
            );

            long uniqueRequestedIds =
                    request.getAllowedCollegeIds().stream().distinct().count();

            if (colleges.size() != uniqueRequestedIds) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "One or more college IDs are invalid"
                );
            }
        }

        job.setAllowedColleges(colleges);

        job.setAllowedStreams(
                request.getAllowedStreams() != null
                        ? request.getAllowedStreams()
                        : new ArrayList<>()
        );

        job.setMinCGPA(request.getMinCGPA());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setIsActive(true);

        return mapJobToDTO(jobRepository.save(job));
    }


    // =====================================================
    // 4. GET ALL COMPANY JOBS
    // =====================================================

    public List<JobResponseDTO> getMyJobs(String email) {

        Company company = getCompanyByEmail(email);

        return jobRepository.findByCompany_Id(company.getId())
                .stream()
                .map(this::mapJobToDTO)
                .toList();
    }


    // =====================================================
    // 5. GET SINGLE COMPANY JOB
    // =====================================================

    public JobResponseDTO getMyJobById(
            String email,
            Long jobId
    ) {

        Company company = getCompanyByEmail(email);

        Job job = getOwnedJob(jobId, company.getId());

        return mapJobToDTO(job);
    }


    // =====================================================
    // 6. UPDATE JOB
    // =====================================================

    public JobResponseDTO updateJob(
            String email,
            Long jobId,
            JobUpdateRequestDTO request
    ) {

        Company company = getApprovedCompanyByEmail(email);

        Job job = getOwnedJob(jobId, company.getId());

        if (request.getTitle() != null) {
            job.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            job.setDescription(request.getDescription());
        }

        if (request.getRequirements() != null) {
            job.setRequirements(request.getRequirements());
        }

        if (request.getSkills() != null) {
            job.setSkills(request.getSkills());
        }

        if (request.getLocation() != null) {
            job.setLocation(request.getLocation());
        }

        if (request.getJobType() != null) {
            job.setJobType(request.getJobType());
        }

        if (request.getSalary() != null) {

            Salary salary = job.getSalary();

            if (salary == null) {
                salary = new Salary();
            }

            if (request.getSalary().getMin() != null) {
                salary.setMin(request.getSalary().getMin());
            }

            if (request.getSalary().getMax() != null) {
                salary.setMax(request.getSalary().getMax());
            }

            if (request.getSalary().getCurrency() != null) {
                salary.setCurrency(request.getSalary().getCurrency());
            }

            if (salary.getMin() != null
                    && salary.getMax() != null
                    && salary.getMin() > salary.getMax()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Minimum salary cannot exceed maximum salary"
                );
            }

            job.setSalary(salary);
        }

        if (request.getAllowedCollegeIds() != null) {

            List<College> colleges = collegeRepository.findAllById(
                    request.getAllowedCollegeIds()
            );

            long uniqueRequestedIds =
                    request.getAllowedCollegeIds().stream().distinct().count();

            if (colleges.size() != uniqueRequestedIds) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "One or more college IDs are invalid"
                );
            }

            job.setAllowedColleges(colleges);
        }

        if (request.getAllowedStreams() != null) {
            job.setAllowedStreams(request.getAllowedStreams());
        }

        if (request.getMinCGPA() != null) {
            job.setMinCGPA(request.getMinCGPA());
        }

        if (request.getApplicationDeadline() != null) {
            job.setApplicationDeadline(request.getApplicationDeadline());
        }

        if (request.getIsActive() != null) {
            job.setIsActive(request.getIsActive());
        }

        return mapJobToDTO(jobRepository.save(job));
    }


    // =====================================================
    // 7. DELETE JOB
    // =====================================================

    public void deleteJob(String email, Long jobId) {

        Company company = getApprovedCompanyByEmail(email);

        Job job = getOwnedJob(jobId, company.getId());

        if (!applicationRepository.findByJob_Id(jobId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Job has applications and cannot be deleted"
            );
        }

        jobRepository.delete(job);
    }


    // =====================================================
    // 8. GET COMPANY APPLICATIONS
    // =====================================================

    public List<ApplicationResponseDTO> getMyApplications(String email) {

        Company company = getCompanyByEmail(email);

        Set<Long> companyJobIds = jobRepository
                .findByCompany_Id(company.getId())
                .stream()
                .map(Job::getId)
                .collect(Collectors.toSet());

        return applicationRepository.findAll()
                .stream()
                .filter(application ->
                        companyJobIds.contains(application.getJob().getId())
                )
                .map(this::mapApplicationToDTO)
                .toList();
    }


    // =====================================================
    // 9. UPDATE APPLICATION STATUS
    // =====================================================

    public ApplicationResponseDTO updateApplicationStatus(
            String email,
            Long applicationId,
            ApplicationStatusUpdateDTO request
    ) {

        Company company = getApprovedCompanyByEmail(email);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        if (!application.getJob().getCompany().getId()
                .equals(company.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another company's application"
            );
        }

        String status = request.getStatus()
                .trim()
                .toLowerCase(Locale.ROOT);

        Set<String> allowedStatuses = Set.of(
                "applied",
                "shortlisted",
                "rejected",
                "hired"
        );

        if (!allowedStatuses.contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status. Allowed: applied, shortlisted, rejected, hired"
            );
        }

        application.setStatus(status);
        application.setStatusUpdatedAt(LocalDateTime.now());

        return mapApplicationToDTO(
                applicationRepository.save(application)
        );
    }


    // =====================================================
    // 10. EXISTING ADMIN COMPANY APPROVAL METHOD
    // =====================================================

    public Company updateApproval(
            Long companyId,
            Boolean isApproved
    ) {

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Company not found"
                ));

        company.setIsApproved(isApproved);

        return companyRepository.save(company);
    }


    // =====================================================
    // 11. HELPER METHODS
    // =====================================================

    private Company getCompanyByEmail(String email) {

        return companyRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Company account not found"
                ));
    }

    private Company getApprovedCompanyByEmail(String email) {

        Company company = getCompanyByEmail(email);

        if (!Boolean.TRUE.equals(company.getIsApproved())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Company account is not approved"
            );
        }

        return company;
    }

    private Job getOwnedJob(Long jobId, Long companyId) {

        return jobRepository.findByIdAndCompany_Id(jobId, companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found for this company"
                ));
    }


    // =====================================================
    // 12. COMPANY MAPPER
    // =====================================================

    private CompanyResponseDTO mapCompanyToDTO(Company company) {

        CompanyResponseDTO dto = new CompanyResponseDTO();

        dto.setId(company.getId());
        dto.setName(company.getName());
        dto.setEmail(company.getEmail());
        dto.setWebsite(company.getWebsite());
        dto.setIndustry(company.getIndustry());
        dto.setSize(company.getSize());
        dto.setDescription(company.getDescription());
        dto.setAddress(company.getAddress());
        dto.setCity(company.getCity());
        dto.setState(company.getState());
        dto.setPhone(company.getPhone());
        dto.setIsApproved(company.getIsApproved());
        dto.setRole(company.getRole());
        dto.setCreatedAt(company.getCreatedAt());

        return dto;
    }


    // =====================================================
    // 13. JOB MAPPER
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
    // 14. APPLICATION MAPPER
    // =====================================================

    private ApplicationResponseDTO mapApplicationToDTO(
            Application application
    ) {

        ApplicationResponseDTO dto = new ApplicationResponseDTO();

        Job job = application.getJob();

        dto.setId(application.getId());

        dto.setJobId(job.getId());
        dto.setJobTitle(job.getTitle());

        dto.setStudentId(application.getStudent().getId());

        dto.setStudentName(
                application.getStudent().getFirstName()
                        + " "
                        + application.getStudent().getLastName()
        );

        dto.setStudentEmail(application.getStudent().getEmail());
        dto.setCompanyName(job.getCompany().getName());

        dto.setStatus(application.getStatus());
        dto.setCoverLetter(application.getCoverLetter());
        dto.setAppliedAt(application.getAppliedAt());
        dto.setStatusUpdatedAt(application.getStatusUpdatedAt());
        dto.setCreatedAt(application.getCreatedAt());

        return dto;
    }
}
