package com.mgm.college_placement_backend.repository;

import com.mgm.college_placement_backend.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByIsActiveTrue();

    List<Job> findByCompany_Id(Long companyId);

    List<Job> findByCompany_IdAndIsActiveTrue(Long companyId);


    Optional<Job> findByIdAndCompany_Id(Long jobId, Long companyId);
}