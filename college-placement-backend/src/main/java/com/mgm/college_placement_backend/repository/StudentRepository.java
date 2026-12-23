package com.mgm.college_placement_backend.repository;

import com.mgm.college_placement_backend.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Student> findByRollNumber(String rollNumber);

    List<Student> findByCollege_Id(Long collegeId);
}