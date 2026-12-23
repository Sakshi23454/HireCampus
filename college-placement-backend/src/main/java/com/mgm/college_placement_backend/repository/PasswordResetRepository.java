package com.mgm.college_placement_backend.repository;

import com.mgm.college_placement_backend.entity.PasswordReset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetRepository
        extends JpaRepository<PasswordReset, Long> {

    Optional<PasswordReset> findByToken(String token);

    void deleteByToken(String token);

    void deleteByEmailAndRole(String email, String role);
}