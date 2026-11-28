package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileResponse {

    private Long id;

    private Long userId;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private String location;

    private String bio;

    private String skills;

    private String education;

    private String experience;

    private String resume;

    private String profileImage;

    private String linkedinUrl;

    private String githubUrl;

    private String portfolioUrl;

    private String profileType;
}