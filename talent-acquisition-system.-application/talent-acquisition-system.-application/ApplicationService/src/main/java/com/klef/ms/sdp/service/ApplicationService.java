package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.ApplicationRequest;
import com.klef.ms.sdp.dto.ApplicationResponse;

public interface ApplicationService {

    // Create a new job application
    ApplicationResponse saveApplication(ApplicationRequest request);

    // Get all job applications
    List<ApplicationResponse> getAllApplications();

    // Get application by ID
    ApplicationResponse getApplicationById(Long id);

    // Get applications by user ID
    List<ApplicationResponse> getApplicationsByUserId(Long userId);

    // Get applications by job ID
    List<ApplicationResponse> getApplicationsByJobId(Long jobId);

    // Update application
    ApplicationResponse updateApplication(
            Long id,
            ApplicationRequest request);

    // Delete application
    void deleteApplication(Long id);
}
