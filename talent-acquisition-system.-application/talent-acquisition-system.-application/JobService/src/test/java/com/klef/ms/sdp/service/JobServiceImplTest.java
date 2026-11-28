package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.client.ProfileClient;
import com.klef.ms.sdp.dto.JobRequest;
import com.klef.ms.sdp.dto.JobResponse;
import com.klef.ms.sdp.entity.Job;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.JobRepository;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private ProfileClient profileClient;

    @InjectMocks
    private JobServiceImpl jobService;

    private Job sampleJob;
    private JobRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleJob = Job.builder()
                .id(1L)
                .title("Software Engineer")
                .recruiterId(10L)
                .companyId(100L)
                .categoryId(5L)
                .location("Hyderabad")
                .jobType("FULL_TIME")
                .salaryMin(60000.0)
                .salaryMax(120000.0)
                .experienceRequired(2)
                .skills("Java, Spring Boot")
                .status("OPEN")
                .build();

        sampleRequest = new JobRequest();
        sampleRequest.setTitle("Software Engineer");
        sampleRequest.setRecruiterId(10L);
        sampleRequest.setCompanyId(100L);
        sampleRequest.setCategoryId(5L);
        sampleRequest.setLocation("Hyderabad");
        sampleRequest.setJobType("FULL_TIME");
        sampleRequest.setSalaryMin(60000.0);
        sampleRequest.setSalaryMax(120000.0);
        sampleRequest.setExperienceRequired(2);
        sampleRequest.setSkills("Java, Spring Boot");
        sampleRequest.setStatus("OPEN");
    }

    @Test
    void testAddJob() {
        when(jobRepository.save(any(Job.class))).thenReturn(sampleJob);

        JobResponse response = jobService.addjob(sampleRequest);

        assertNotNull(response);
        assertEquals("Software Engineer", response.getTitle());
        assertEquals("Hyderabad", response.getLocation());
        verify(jobRepository, times(1)).save(any(Job.class));
    }

    @Test
    void testGetJobById_Success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(sampleJob));

        JobResponse response = jobService.getById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Software Engineer", response.getTitle());
    }

    @Test
    void testGetJobById_NotFound() {
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> jobService.getById(99L));
    }

    @Test
    void testGetAllJobs() {
        when(jobRepository.findAll()).thenReturn(List.of(sampleJob));

        List<JobResponse> responses = jobService.getalljob();

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
    }

    @Test
    void testUpdateJob_Success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(sampleJob));
        when(jobRepository.save(any(Job.class))).thenReturn(sampleJob);

        JobResponse response = jobService.updatejob(1L, sampleRequest);

        assertNotNull(response);
        assertEquals("Software Engineer", response.getTitle());
        verify(jobRepository, times(1)).save(any(Job.class));
    }

    @Test
    void testDeleteJob_Success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(sampleJob));
        doNothing().when(jobRepository).delete(sampleJob);

        String result = jobService.deletejob(1L);

        assertEquals("Job deleted successfully", result);
        verify(jobRepository, times(1)).delete(sampleJob);
    }
}
