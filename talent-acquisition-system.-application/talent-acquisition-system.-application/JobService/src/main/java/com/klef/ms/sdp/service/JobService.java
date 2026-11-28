package com.klef.ms.sdp.service;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.klef.ms.sdp.dto.JobRequest;
import com.klef.ms.sdp.dto.JobResponse;
import com.klef.ms.sdp.dto.ProfileResponse;

public interface JobService {
    JobResponse addjob(JobRequest request);
    
    JobResponse updatejob(long id, JobRequest request);
    
    String deletejob(long id);
    
    List<JobResponse> Recruiterjob(long recruiterId);
    
    List<JobResponse> getalljob();
    
    JobResponse getById(long id);
    
    List<JobResponse> getByLocation(String location);
    
    List<JobResponse> getByskill(String skill);
    
	List<JobResponse> getByTilte(String title);
	//service to service communication from profile
	List<ProfileResponse> displayallprofile();
    List<ProfileResponse>displaybyid(long id);
    List<ProfileResponse>displaybyskill(String skill);
	
}
