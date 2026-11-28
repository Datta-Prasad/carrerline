package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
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

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private JobClient jobClient;

    @Mock
    private ProfileClient profileClient;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private Application sampleApplication;
    private ApplicationRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleApplication = Application.builder()
                .applicationId(1L)
                .jobId(10L)
                .userId(20L)
                .status("APPLIED")
                .build();

        sampleRequest = new ApplicationRequest();
        sampleRequest.setJobId(10L);
        sampleRequest.setUserId(20L);
        sampleRequest.setStatus("APPLIED");
    }

    @Test
    void testSaveApplication_Success() {
        when(jobClient.getJobById(10L)).thenReturn(JobResponse.builder().id(10L).title("Java Dev").build());
        when(profileClient.getProfilesByUserId(20L)).thenReturn(List.of(
                ProfileResponse.builder().id(1L).userId(20L).firstName("Sai").build()
        ));
        when(applicationRepository.save(any(Application.class))).thenReturn(sampleApplication);

        ApplicationResponse response = applicationService.saveApplication(sampleRequest);

        assertNotNull(response);
        assertEquals(1L, response.getApplicationId());
        assertEquals("APPLIED", response.getStatus());
        verify(applicationRepository, times(1)).save(any(Application.class));
    }

    @Test
    void testSaveApplication_RequiresBearerTokenForJobValidation() {
        FeignException unauthorized = mock(FeignException.class);
        when(unauthorized.status()).thenReturn(HttpStatus.UNAUTHORIZED.value());
        when(jobClient.getJobById(10L)).thenThrow(unauthorized);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.saveApplication(sampleRequest));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals(
                "A valid bearer token is required to access the Job service",
                exception.getReason());
        verify(applicationRepository, never()).save(any(Application.class));
        verifyNoInteractions(profileClient);
    }

    @Test
    void testGetApplicationById_Success() {
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(sampleApplication));

        ApplicationResponse response = applicationService.getApplicationById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getApplicationId());
    }

    @Test
    void testGetApplicationById_NotFound() {
        when(applicationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.getApplicationById(99L));
    }

    @Test
    void testGetApplicationsByUserId() {
        when(applicationRepository.findByUserId(20L)).thenReturn(List.of(sampleApplication));

        List<ApplicationResponse> responses = applicationService.getApplicationsByUserId(20L);

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
    }

    @Test
    void testDeleteApplication() {
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(sampleApplication));
        doNothing().when(applicationRepository).delete(sampleApplication);

        applicationService.deleteApplication(1L);

        verify(applicationRepository, times(1)).delete(sampleApplication);
    }

    @Test
    void testJobServiceFallback() {
        List<JobResponse> fallbackJobs = applicationService.JobServiceFallback(new RuntimeException("Connection timed out"));
        assertNotNull(fallbackJobs);
        assertTrue(fallbackJobs.isEmpty());
    }
}
