package com.klef.ms.sdp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.dto.JobResponse;
import com.klef.ms.sdp.entity.Job;
@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByLocationContaining(String location);
    List<Job> findBySkillsContaining(String skill);
    List<Job> findByTitleContaining(String title);
    List<Job> findByRecruiterId(long recruiterId);
}
