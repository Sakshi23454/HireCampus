package com.mgm.college_placement_backend.service;

import com.mgm.college_placement_backend.dto.PortalDtos.AdminDashboardResponseDTO;
import com.mgm.college_placement_backend.repository.ApplicationRepository;
import com.mgm.college_placement_backend.repository.CollegeRepository;
import com.mgm.college_placement_backend.repository.CompanyRepository;
import com.mgm.college_placement_backend.repository.JobRepository;
import com.mgm.college_placement_backend.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAnalyticsService {

    private final StudentRepository studentRepository;
    private final CollegeRepository collegeRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminAnalyticsService(
            StudentRepository studentRepository,
            CollegeRepository collegeRepository,
            CompanyRepository companyRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository
    ) {
        this.studentRepository = studentRepository;
        this.collegeRepository = collegeRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponseDTO getDashboardAnalytics() {

        AdminDashboardResponseDTO response =
                new AdminDashboardResponseDTO();

        // Total students
        response.setTotalStudents(studentRepository.count());

        // Total colleges
        response.setTotalColleges(collegeRepository.count());

        // Total companies
        response.setTotalCompanies(companyRepository.count());

        // Approved companies
        response.setApprovedCompanies(
                companyRepository.countByIsApprovedTrue()
        );

        // Pending companies
        response.setPendingCompanies(
                companyRepository.countByIsApprovedFalse()
        );

        // Total jobs
        response.setTotalJobs(jobRepository.count());

        // Total applications
        response.setTotalApplications(applicationRepository.count());

        // Distinct students with selected applications
        response.setPlacedStudents(
                applicationRepository.countDistinctStudentsByStatus("selected")
        );

        return response;
    }
}