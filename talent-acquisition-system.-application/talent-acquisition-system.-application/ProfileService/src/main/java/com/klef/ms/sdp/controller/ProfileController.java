package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
import jakarta.validation.Valid;

import com.klef.ms.sdp.dto.ProfileRequest;
import com.klef.ms.sdp.dto.ProfileResponse;
import com.klef.ms.sdp.service.ProfileService;

@RestController
@RequestMapping("/profile")
@CrossOrigin(origins = "*")
public class ProfileController {

    @Autowired
    private ProfileService service;

    // Candidate creates profile
    @PostMapping("/addprofile")
    public ResponseEntity<ProfileResponse> addprofile(@Valid @RequestBody ProfileRequest request) {
        return ResponseEntity.ok(service.addprofile(request));
    }

    // Candidate updates profile
    @PutMapping("/updateprofile/{id}")
    public ResponseEntity<ProfileResponse> updateprofile(
            @Valid @RequestBody ProfileRequest request,
            @PathVariable long id) {
        return ResponseEntity.ok(service.updateprofile(request, id));
    }

    // Recruiter reviews all profiles
    @GetMapping("/displayallprofile")
    public ResponseEntity<List<ProfileResponse>> displayallprofile() {
        return ResponseEntity.ok(service.display());
    }

    // View profile by ID
    @GetMapping("/displaybyid/{id}")
    public ResponseEntity<List<ProfileResponse>> displaybyid(@PathVariable long id) {
        return ResponseEntity.ok(service.displayByprofileid(id));
    }

    // View profile by User ID
    @GetMapping("/displaybyuserid/{userId}")
    public ResponseEntity<List<ProfileResponse>> displayByUserId(@PathVariable long userId) {
        return ResponseEntity.ok(service.displayByUserId(userId));
    }

    // Search profiles by skill
    @GetMapping("/skill/{skill}")
    public ResponseEntity<List<ProfileResponse>> displayskill(@PathVariable String skill) {
        return ResponseEntity.ok(service.displayByskill(skill));
    }

    // Search profiles by location
    @GetMapping("/location/{location}")
    public ResponseEntity<List<ProfileResponse>> displaylocation(@PathVariable String location) {
        return ResponseEntity.ok(service.displayByloation(location));
    }

    // Search profiles by profile type
    @GetMapping("/type/{profileType}")
    public ResponseEntity<List<ProfileResponse>> displayprofiletype(@PathVariable String profileType) {
        return ResponseEntity.ok(service.profiletype(profileType));
    }

    // Delete profile
    @DeleteMapping("/deleteprofile/{id}")
    public ResponseEntity<String> deleteprofile(@PathVariable long id) {
        service.deleteprofile(id);
        return ResponseEntity.ok("Profile deleted successfully");
    }

}
