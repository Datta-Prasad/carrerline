package com.klef.ms.sdp.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "job_table")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id",nullable = false,length = 200)
    private Long id;
    @Column(name = "title", length = 200, nullable = false)
    private String title;
    @Column(name = "recruiterid", nullable = false)
    private Long recruiterId;
    @Column(name = "companyid", nullable = false)
    private Long companyId;
    @Column(name = "categoryid", nullable = false)
    private Long categoryId;
    @Column(name = "location", length = 200, nullable = false)
    private String location;
    @Column(name = "jobtype", length = 100, nullable = false)
    private String jobType;
    @Column(name = "salarymin")
    private Double salaryMin;
    @Column(name = "salarymax")
    private Double salaryMax;
    @Column(name = "experiencerequired")
    private Integer experienceRequired;
    @Column(name = "skills", length = 500)
    private String skills;
    @Column(name = "status", length = 50, nullable = false)
    private String status;
    @CreationTimestamp  
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}