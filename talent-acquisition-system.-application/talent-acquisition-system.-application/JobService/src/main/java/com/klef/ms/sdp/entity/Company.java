package com.klef.ms.sdp.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.klef.ms.sdp.dto.CompanyResponse.CompanyResponseBuilder;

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
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "company_table")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "name", nullable = false, length = 200)
    private String name;
    @Column(name = "description", nullable = false, length = 500)
    private String description;
    @Column(name = "website", nullable = false, length = 200)
    private String website;
    @Column(name = "industry", length = 100)
    private String industry;
    @Column(name = "location", length = 200)
    private String location;
    @Column(name = "company_size", length = 100)
    private String companySize;
    @Column(name = "logo_url", length = 500)
    private String logoUrl;
    @CreationTimestamp
    private LocalDateTime createdAt;
	
	
	
	
}