package com.mgm.college_placement_backend.repository;

import com.mgm.college_placement_backend.entity.College;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CollegeRepository extends JpaRepository<College, Long> {

    Optional<College> findByEmail(String email);

    boolean existsByEmail(String email);
}