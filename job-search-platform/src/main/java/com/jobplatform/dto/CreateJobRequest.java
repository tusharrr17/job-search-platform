package com.jobplatform.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CreateJobRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Company is required")
    @Size(max = 150)
    private String company;

    @NotBlank(message = "Location is required")
    @Size(max = 150)
    private String location;

    private String description;

    @NotBlank(message = "Employment type is required")
    @Size(max = 50)
    private String employmentType;

    @DecimalMin(value = "0.0")
    private BigDecimal salaryMin;

    @DecimalMin(value = "0.0")
    private BigDecimal salaryMax;

    @Size(max = 500)
    private String skills;

    // --- Getters and Setters ---

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }

    public BigDecimal getSalaryMin() { return salaryMin; }
    public void setSalaryMin(BigDecimal salaryMin) { this.salaryMin = salaryMin; }

    public BigDecimal getSalaryMax() { return salaryMax; }
    public void setSalaryMax(BigDecimal salaryMax) { this.salaryMax = salaryMax; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
}
