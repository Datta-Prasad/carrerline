package com.klef.ms.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.config.JobFeignConfiguration;
import com.klef.ms.sdp.dto.JobResponse;



@FeignClient(name = "JOB-SERVICE", configuration = JobFeignConfiguration.class)
public interface JobClient {

    @GetMapping("/jobs/displayall")
    List<JobResponse> getAllJobs();

    @GetMapping("/jobs/display/{id}")
    JobResponse getJobById(@PathVariable("id") Long id);
}
