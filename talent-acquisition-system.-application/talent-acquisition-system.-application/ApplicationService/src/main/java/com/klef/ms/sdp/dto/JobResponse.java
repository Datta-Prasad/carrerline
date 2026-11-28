package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {

    private Long id;
    private String title;
    private Long recruiterId;
    private Long companyId;
    private Long categoryId;
    private String location;
    private String jobType;
    private Double salaryMin;
    private Double salaryMax;
    private Integer experienceRequired;
    private String skills;
    private String status;
}
