package com.klef.ms.sdp.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.ProfileRequest;
import com.klef.ms.sdp.dto.ProfileResponse;
import com.klef.ms.sdp.entity.Profile;
import com.klef.ms.sdp.exception.GlobalExceptionHandler;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.ProfileRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository repo;

    public ProfileServiceImpl(ProfileRepository repo) {
        this.repo = repo;
    }

    //add
	@Override
	public ProfileResponse addprofile(ProfileRequest profile) {
		Profile profiles=Profile.builder()
	            
	            .userId(profile.getUserid())
	            .firstName(profile.getFirstName())
	            .lastName(profile.getLastName())
	            .email(profile.getEmail())
	            .phone(profile.getPhone())
	            .location(profile.getLocation())
	            .bio(profile.getBio())
	            .skills(profile.getSkills())
	            .education(profile.getEducation())
	            .experience(profile.getExperience())
	            .resume(profile.getResume())
	            .profileImage(profile.getProfileImage())
	            .linkedinUrl(profile.getLinkedinUrl())
	            .githubUrl(profile.getGithubUrl())
	            .portfolioUrl(profile.getPortfolioUrl())
	            .profileType(profile.getProfileType())
	            .build();
		return mapToResponse(repo.save(profiles));
	}
//add
	@Override
	public ProfileResponse updateprofile(ProfileRequest profile,long id) {
		Optional<Profile>optinal=repo.findById(id);
		if(optinal.isPresent()) {
			Profile pro=optinal.get();		     
		           pro .setUserId(profile.getUserid());
		            pro.setFirstName(profile.getFirstName());
		            pro.setLastName(profile.getLastName());
		            pro.setEmail(profile.getEmail());
		            pro .setPhone(profile.getPhone());
		            pro.setLocation(profile.getLocation());
		            pro.setBio(profile.getBio());
		            pro .setSkills(profile.getSkills());
		            pro .setEducation(profile.getEducation());
		            pro.setExperience(profile.getExperience());
		            pro.setResume(profile.getResume());
		            pro .setProfileImage(profile.getProfileImage());
		            pro .setLinkedinUrl(profile.getLinkedinUrl());
		            pro .setGithubUrl(profile.getGithubUrl());
		            pro .setPortfolioUrl(profile.getPortfolioUrl());
		            pro .setProfileType(profile.getProfileType());
		            
			return mapToResponse(repo.save(pro));
			
		}
		else {
			 throw new ResourceNotFoundException(
		                "Profile not found with id : " + id
		        );
		}
	}
//display
	@Override
	public List<ProfileResponse> display() {
		return repo.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
	}
//deleted
	@Override
	public void deleteprofile(long id) {
		boolean flag=repo.existsById(id);
		if(flag) {
			repo.deleteById(id);
			
		}
		else {
			 throw new ResourceNotFoundException(
		                "Profile not found with id : " + id);
		}
	
	}
//loaction
	@Override
	public List<ProfileResponse> displayByloation(String location) {
		return repo.findByLocationContaining(location).stream().map(this::mapToResponse).collect(Collectors.toList());
	}
	
//job seeker/recuriter
	@Override
	public List<ProfileResponse> profiletype(String profileType) {
		 return repo.findByProfileType(profileType)
		            .stream()
		            .map(this::mapToResponse)
		            .collect(Collectors.toList());
	}
	
	public ProfileResponse mapToResponse(Profile profile) {

	    return ProfileResponse.builder()
	            .id(profile.getId())
	            .userId(profile.getUserId())
	            .firstName(profile.getFirstName())
	            .lastName(profile.getLastName())
	            .email(profile.getEmail())
	            .phone(profile.getPhone())
	            .location(profile.getLocation())
	            .bio(profile.getBio())
	            .skills(profile.getSkills())
	            .education(profile.getEducation())
	            .experience(profile.getExperience())
	            .resume(profile.getResume())
	            .profileImage(profile.getProfileImage())
	            .linkedinUrl(profile.getLinkedinUrl())
	            .githubUrl(profile.getGithubUrl())
	            .portfolioUrl(profile.getPortfolioUrl())
	            .profileType(profile.getProfileType())
	            .build();
	}
	//display by id
	@Override
	public List<ProfileResponse> displayByprofileid(long id) {
		  return repo.findById(id)
		            .stream()
		            .map(this::mapToResponse)
		            .collect(Collectors.toList());
	}

	@Override
	@CircuitBreaker(name = "profileService")
	public List<ProfileResponse> displayByUserId(long userId) {
		return repo.findByUserId(userId)
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	//display by skill
	@Override
	public List<ProfileResponse> displayByskill(String skill) {
		return repo.findBySkillsContaining(skill).stream().map(this::mapToResponse).collect(Collectors.toList());
	}
	
}
