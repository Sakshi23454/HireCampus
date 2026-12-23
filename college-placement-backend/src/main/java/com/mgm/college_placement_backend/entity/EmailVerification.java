package com.mgm.college_placement_backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "email_verifications",
        indexes = {
                @Index(name = "idx_email_verification_expiry", columnList = "expires_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class EmailVerification extends BaseEntity {

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @PrePersist
    protected void onTokenCreate() {
        if (expiresAt == null) {
            expiresAt = LocalDateTime.now().plusHours(24);
        }
    }
}

