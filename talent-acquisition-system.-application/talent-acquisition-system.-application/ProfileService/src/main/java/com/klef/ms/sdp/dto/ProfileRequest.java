package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.Pattern;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileRequest {

   private long userid;
    @NotBlank(message = "First name is required")
    @Size(max = 200, message = "First name must not exceed 200 characters")
    private String firstName;

    @Size(max = 200, message = "Last name must not exceed 200 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(
        regexp = "^[6-9][0-9]{9}$",
        message = "Enter a valid 10 digit phone number"
    )
    private String phone;

    @NotBlank(message = "Location is required")
    private String location;

    @Size(max = 500, message = "Bio must not exceed 500 characters")
    private String bio;

    @NotBlank(message = "Skills are required")
    private String skills;

    @NotBlank(message = "Education is required")
    private String education;

    private String experience;

    private String resume;

    private String profileImage;

    private String linkedinUrl;

    private String githubUrl;

    private String portfolioUrl;

    @NotBlank(message = "Profile type is required")
    @Pattern(regexp = "JOB_SEEKER|RECRUITER",message = "Profile type must be JOB_SEEKER or RECRUITER")
    private String profileType;

	
}