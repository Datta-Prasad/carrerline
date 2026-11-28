package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class JobRequest {
    @NotBlank(message = "Job title is required")
    private String title;
    @NotNull(message = "Recruiter ID is required")
    private Long recruiterId;
    @NotNull(message = "Company ID is required")
    private Long companyId;
    @NotNull(message = "Category ID is required")
    private Long categoryId;
    @NotBlank(message = "Location is required")
    private String location;
    @NotBlank(message = "Job type is required")
    private String jobType;
    @PositiveOrZero(message = "Minimum salary cannot be negative")
    private Double salaryMin;
    @PositiveOrZero(message = "Maximum salary cannot be negative")
    private Double salaryMax;
    @PositiveOrZero(message = "Experience cannot be negative")
    private Integer experienceRequired;
    @NotBlank(message = "Skills are required")
    private String skills;
    @NotBlank(message = "Status is required")
    private String status;
}