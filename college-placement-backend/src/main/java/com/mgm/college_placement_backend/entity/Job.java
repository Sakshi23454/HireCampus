package com.mgm.college_placement_backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
public class Job extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(
            name = "job_requirements",
            joinColumns = @JoinColumn(name = "job_id")
    )
    @Column(name = "requirement")
    private List<String> requirements = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "job_skills",
            joinColumns = @JoinColumn(name = "job_id")
    )
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String jobType;

    @Embedded
    private Salary salary;

    @ManyToMany
    @JoinTable(
            name = "job_allowed_colleges",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "college_id")
    )
    private List<College> allowedColleges = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "job_allowed_streams",
            joinColumns = @JoinColumn(name = "job_id")
    )
    @Column(name = "stream")
    private List<String> allowedStreams = new ArrayList<>();

    @Column(nullable = false)
    private Double minCGPA;

    @Column(nullable = false)
    private LocalDateTime applicationDeadline;

    @Column(nullable = false)
    private Boolean isActive = true;
}

