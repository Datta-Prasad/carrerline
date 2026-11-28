package com.klef.ms.sdp.entity;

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

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "profile")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "userid", nullable = false)
    private Long userId;
    @Column(name = "firstName", nullable = false, length = 200)
    private String firstName;

    @Column(name = "lastName", nullable = false, length = 200)
    private String lastName;

    @Column(name = "email")
    private String email;

    @Column(name = "phone")
    private String phone;

    @Column(name = "location")
    private String location;

    @Column(name = "bio")
    private String bio;

    @Column(name = "skills")
    private String skills;

    @Column(name = "education")
    private String education;

    @Column(name = "experience")
    private String experience;

    @Column(name = "resume")
    private String resume;

    @Column(name = "profileImage")
    private String profileImage;

    @Column(name = "linkedinUrl")
    private String linkedinUrl;

    @Column(name = "githubUrl")
    private String githubUrl;

    @Column(name = "portfolioUrl")
    private String portfolioUrl;

    @Column(name = "profileType")
    private String profileType;

	
}
