package com.mgm.college_placement_backend.repository;

import com.mgm.college_placement_backend.entity.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailVerificationRepository
        extends JpaRepository<EmailVerification, Long> {

    Optional<EmailVerification> findByToken(String token);

//    void deleteByToken(String token);
      void deleteByEmail(String email);

}