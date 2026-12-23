package com.mgm.college_placement_backend.repository;

import com.mgm.college_placement_backend.entity.Application;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudent_Id(Long studentId);

    List<Application> findByJob_Id(Long jobId);

    Optional<Application> findByStudent_IdAndJob_Id(
            Long studentId,
            Long jobId
    );

    Optional<Application> findByIdAndJob_Company_Id(
            Long applicationId,
            Long companyId
    );

    List<Application> findByStudent_College_Id(Long collegeId);

    List<Application> findByStatus(String status);

    @Query("""
        SELECT COUNT(DISTINCT a.student.id)
        FROM Application a
        WHERE LOWER(a.status) = LOWER(:status)
    """)
    long countDistinctStudentsByStatus(@Param("status") String status);
}