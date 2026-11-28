package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.ApplicationRequest;
import com.klef.ms.sdp.dto.ApplicationResponse;
import com.klef.ms.sdp.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/application")
@CrossOrigin(origins = "*")
public class ApplicationController {

    @Autowired
    private ApplicationService service;

    // CREATE APPLICATION (Job Seeker applies for job)
    @PostMapping("/add")
    public ResponseEntity<ApplicationResponse> saveApplication(
            @Valid @RequestBody ApplicationRequest request) {

        ApplicationResponse response = service.saveApplication(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // GET ALL APPLICATIONS (Recruiter reviews applications)
    @GetMapping("/all")
    public ResponseEntity<List<ApplicationResponse>> getAllApplications() {
        List<ApplicationResponse> applications = service.getAllApplications();
        return new ResponseEntity<>(applications, HttpStatus.OK);
    }

    // GET APPLICATION BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(@PathVariable Long id) {
        ApplicationResponse response = service.getApplicationById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // GET APPLICATIONS BY USER ID (Job seeker tracks their applications)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsByUserId(@PathVariable Long userId) {
        List<ApplicationResponse> response = service.getApplicationsByUserId(userId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // GET APPLICATIONS BY JOB ID (Recruiter tracks applicants for a specific job)
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsByJobId(@PathVariable Long jobId) {
        List<ApplicationResponse> response = service.getApplicationsByJobId(jobId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // UPDATE APPLICATION (Recruiter reviews/shortlists/rejects application)
    @PutMapping("/update/{id}")
    public ResponseEntity<ApplicationResponse> updateApplication(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationRequest request) {

        ApplicationResponse response = service.updateApplication(id, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // DELETE APPLICATION
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteApplication(@PathVariable Long id) {
        service.deleteApplication(id);
        return new ResponseEntity<>("Application deleted successfully", HttpStatus.OK);
    }

}
