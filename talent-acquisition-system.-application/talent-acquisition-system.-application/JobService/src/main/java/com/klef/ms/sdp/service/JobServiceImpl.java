package com.klef.ms.sdp.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.ProfileClient;
import com.klef.ms.sdp.dto.JobRequest;
import com.klef.ms.sdp.dto.JobResponse;
import com.klef.ms.sdp.dto.ProfileResponse;
import com.klef.ms.sdp.entity.Job;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.JobRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository repo;
    private final ProfileClient profileclient;
//add
    @Override
    public JobResponse addjob(JobRequest request) {

        Job job = Job.builder()
                .title(request.getTitle())
                .recruiterId(request.getRecruiterId())
                .categoryId(request.getCategoryId())
                .companyId(request.getCompanyId())
                .location(request.getLocation())
                .jobType(request.getJobType())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .experienceRequired(request.getExperienceRequired())
                .skills(request.getSkills())
                .status(request.getStatus())
                .build();

        return mapToResponse(repo.save(job));
    }
    //update
    @Override
    public JobResponse updatejob(long id, JobRequest request) {

        Optional<Job> optional = repo.findById(id);

        if (optional.isPresent()) {
            Job job = optional.get();
            job.setTitle(request.getTitle());
            job.setRecruiterId(request.getRecruiterId());
            job.setCategoryId(request.getCategoryId());
            job.setCompanyId(request.getCompanyId());
            job.setLocation(request.getLocation());
            job.setJobType(request.getJobType());
            job.setSalaryMin(request.getSalaryMin());
            job.setSalaryMax(request.getSalaryMax());
            job.setExperienceRequired(request.getExperienceRequired());
            job.setSkills(request.getSkills());
            job.setStatus(request.getStatus());

            return mapToResponse(repo.save(job));

        } else {

            throw new ResourceNotFoundException(
                    "Job not found with id : " + id);
        }
    }
//deleted
    @Override
    public String deletejob(long id) {

        Job job = repo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Job not found with id : " + id));

        repo.delete(job);

        return "Job deleted successfully";
    }
// find recruiter id
    @Override
    public List<JobResponse> Recruiterjob(long recruiterId) {

        List<Job> jobs = repo.findByRecruiterId(recruiterId);

        List<JobResponse> response = jobs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return response;
    }
//diplay all job
    @Override
    public List<JobResponse> getalljob() {

        return repo.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
   //get by id
    @Override
    public JobResponse getById(long id) {

        Job job = repo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Job not found with id : " + id));

        return mapToResponse(job);
    }
//loaction
    @Override
    public List<JobResponse> getByLocation(String location) {

        List<JobResponse> job = repo.findByLocationContaining(location)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return job;
    }
//title
    @Override
    public List<JobResponse> getByTilte(String title) {

        List<JobResponse> job = repo.findByTitleContaining(title)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return job;
    }
//skill
    @Override
    public List<JobResponse> getByskill(String skill) {

        List<JobResponse> job = repo.findBySkillsContaining(skill)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return job;
    }

    public JobResponse mapToResponse(Job job) {

        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .recruiterId(job.getRecruiterId())
                .categoryId(job.getCategoryId())
                .companyId(job.getCompanyId())
                .location(job.getLocation())
                .jobType(job.getJobType())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .experienceRequired(job.getExperienceRequired())
                .skills(job.getSkills())
                .status(job.getStatus())
                .build();
    }
    //service to service communication
	@Override
	public List<ProfileResponse> displayallprofile() {
		return profileclient.displayallprofile();
	}
	@Override
	public List<ProfileResponse> displaybyid(long id) {
		return profileclient.displaybyid(id);
	}
	@Override
	public List<ProfileResponse> displaybyskill(String skill) {
		return profileclient.displaybyskill(skill);
	}	
}
