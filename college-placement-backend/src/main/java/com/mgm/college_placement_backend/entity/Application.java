package com.mgm.college_placement_backend.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "applications",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_job_student",
                        columnNames = {"job_id", "student_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Application extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private String status = "applied";

    @Column(nullable = false)
    private LocalDateTime appliedAt;

    @Column(nullable = false)
    private LocalDateTime statusUpdatedAt;

    @Column(columnDefinition = "TEXT")
    private String coverLetter;

    @PrePersist
    protected void onApplicationCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (appliedAt == null) {
            appliedAt = now;
        }

        if (statusUpdatedAt == null) {
            statusUpdatedAt = now;
        }
    }
}

