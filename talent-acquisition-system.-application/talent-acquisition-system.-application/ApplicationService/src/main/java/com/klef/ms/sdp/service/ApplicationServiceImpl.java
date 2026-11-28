package com.klef.ms.sdp.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.klef.ms.sdp.client.JobClient;
import com.klef.ms.sdp.client.ProfileClient;
import com.klef.ms.sdp.dto.ApplicationRequest;
import com.klef.ms.sdp.dto.ApplicationResponse;
import com.klef.ms.sdp.dto.JobResponse;
import com.klef.ms.sdp.dto.ProfileResponse;
import com.klef.ms.sdp.entity.Application;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.ApplicationRepository;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    private ApplicationRepository repository;

    @Autowired
    private JobClient jobClient;

    @Autowired
    private ProfileClient profileClient;

    @Override
    public ApplicationResponse saveApplication(ApplicationRequest request) {

        validateReferencedRecords(request);

        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        Application application = Application.builder()
                .jobId(request.getJobId())
                .userId(request.getUserId())
                .status(request.getStatus())
                .appliedDate(now)
                .updatedAt(now)
                .build();

        Application savedApplication = repository.save(application);

        return mapToResponse(savedApplication);
    }

    private void validateReferencedRecords(ApplicationRequest request) {
        try {
            jobClient.getJobById(request.getJobId());
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Job not found with id : " + request.getJobId());
        } catch (FeignException ex) {
            if (ex.status() == HttpStatus.UNAUTHORIZED.value()) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "A valid bearer token is required to access the Job service",
                        ex);
            }
            if (ex.status() == HttpStatus.FORBIDDEN.value()) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "The current user is not authorized to access the Job service",
                        ex);
            }
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Job service is unavailable; application was not saved",
                    ex);
        }

        try {
            List<ProfileResponse> profiles = profileClient.getProfilesByUserId(request.getUserId());
            boolean profileExists = profiles != null && profiles.stream()
                    .anyMatch(profile -> request.getUserId().equals(profile.getUserId()));
            if (!profileExists) {
                throw new ResourceNotFoundException("Profile not found for user id : " + request.getUserId());
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Profile not found for user id : " + request.getUserId());
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (FeignException ex) {
            if (ex.status() == HttpStatus.UNAUTHORIZED.value()) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "A valid bearer token is required to access the Profile service",
                        ex);
            }
            if (ex.status() == HttpStatus.FORBIDDEN.value()) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "The current user is not authorized to access the Profile service",
                        ex);
            }
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Profile service is unavailable; application was not saved",
                    ex);
        }
    }

    @CircuitBreaker(name = "jobService", fallbackMethod = "JobServiceFallback")
    public List<JobResponse> getAllJobs() {
        return jobClient.getAllJobs();
    }

    public List<JobResponse> JobServiceFallback(Throwable throwable) {
        System.out.println("Job Service fallback executed: " + throwable.getMessage());
        return Collections.emptyList();
    }

    @CircuitBreaker(name = "profileService", fallbackMethod = "ProfileServiceFallback")
    public List<ProfileResponse> getAllProfiles() {
        return profileClient.getAllProfiles();
    }

    public List<ProfileResponse> ProfileServiceFallback(Throwable throwable) {
        System.out.println("Profile Service fallback executed: " + throwable.getMessage());
        return Collections.emptyList();
    }

    @Override
    public List<ApplicationResponse> getAllApplications() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApplicationResponse getApplicationById(Long id) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id : " + id));

        return mapToResponse(application);
    }

    @Override
    public List<ApplicationResponse> getApplicationsByUserId(Long userId) {
        return repository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApplicationResponse> getApplicationsByJobId(Long jobId) {
        return repository.findByJobId(jobId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApplicationResponse updateApplication(Long id, ApplicationRequest request) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id : " + id));

        application.setStatus(request.getStatus());
        application.setUpdatedAt(java.time.LocalDateTime.now());

        Application updatedApplication = repository.save(application);

        return mapToResponse(updatedApplication);
    }

    @Override
    public void deleteApplication(Long id) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id : " + id));

        repository.delete(application);
    }

    private ApplicationResponse mapToResponse(Application application) {
        return ApplicationResponse.builder()
                .applicationId(application.getApplicationId())
                .jobId(application.getJobId())
                .userId(application.getUserId())
                .status(application.getStatus())
                .appliedDate(application.getAppliedDate())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
