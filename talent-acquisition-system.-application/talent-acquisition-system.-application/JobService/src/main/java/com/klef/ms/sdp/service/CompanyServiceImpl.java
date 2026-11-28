package com.klef.ms.sdp.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.CompanyRequest;
import com.klef.ms.sdp.dto.CompanyResponse;
import com.klef.ms.sdp.entity.Company;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.CompanyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService{
	private final CompanyRepository repo;

	@Override
	public CompanyResponse addcompany(CompanyRequest company) {
		Company com=Company.builder()
				.name(company.getName())
				.description(company.getDescription())
				.website(company.getWebsite())
				.industry(company.getIndustry())
				.location(company.getLocation())
				.companySize(company.getCompanySize())
				.logoUrl(company.getLogoUrl())
				.build();
		return mapToResponse(repo.save(com));
	}

	@Override
	public List<Company> getallcompany() {
		return repo.findAll().stream().collect(Collectors.toList());
	}

	@Override
	public CompanyResponse getcompanybyid(long id) {
		Company com=repo.findById(id).orElseThrow(()->new ResourceNotFoundException(
                "company not found with id : " + id));
		return mapToResponse(com);
	}

	@Override
	public CompanyResponse updatecompany(long id, CompanyRequest company) {
	    Optional<Company> optinal = repo.findById(id);
	    if (optinal.isPresent()) {
	        Company com = optinal.get();
	        com.setName(company.getName());
	        com.setDescription(company.getDescription());
	        com.setWebsite(company.getWebsite());
	        com.setIndustry(company.getIndustry());
	        com.setLocation(company.getLocation());
	        com.setCompanySize(company.getCompanySize());
	        com.setLogoUrl(company.getLogoUrl());

	        return mapToResponse(repo.save(com));
	    }
	    else {
	        throw new ResourceNotFoundException(
	                "Company not found with id : " + id);
	    }
	}

	@Override
	public String deletebyid(long id) {

	    if (repo.existsById(id)) {

	        repo.deleteById(id);

	        return "Successfully deleted";

	    } else {

	        throw new ResourceNotFoundException(
	                "Company not found with id : " + id);
	    }
	}
	public CompanyResponse mapToResponse(Company company) {
		return CompanyResponse.builder()
				.id(company.getId())
				.name(company.getName())
				.description(company.getDescription())
				.website(company.getWebsite())
				.industry(company.getIndustry())
				.location(company.getLocation())
				.companySize(company.getCompanySize())
				.logoUrl(company.getLogoUrl())
				.build();
	}

}
