package com.jobplatform.dto;

import com.jobplatform.entity.Job;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class JobResponse {

    private Long id;
    private String title;
    private String company;
    private String location;
    private String description;
    private String employmentType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static JobResponse fromEntity(Job job) {
        JobResponse response = new JobResponse();
        response.id = job.getId();
        response.title = job.getTitle();
        response.company = job.getCompany();
        response.location = job.getLocation();
        response.description = job.getDescription();
        response.employmentType = job.getEmploymentType();
        response.salaryMin = job.getSalaryMin();
        response.salaryMax = job.getSalaryMax();
        response.skills = job.getSkills();
        response.createdAt = job.getCreatedAt();
        response.updatedAt = job.getUpdatedAt();
        return response;
    }

    // --- Getters (no setters — response is read-only) ---

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getEmploymentType() { return employmentType; }
    public BigDecimal getSalaryMin() { return salaryMin; }
    public BigDecimal getSalaryMax() { return salaryMax; }
    public String getSkills() { return skills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
