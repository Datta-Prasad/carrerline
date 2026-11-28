package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
public class CompanyRequest {
	
         @NotBlank
	    private String name;
	    @NotBlank(message = "Description is required")
	    private String description;
	    @NotBlank(message = "Website is required")
	    private String website;
	    @NotBlank(message = "Industry is required")
	    private String industry;
	    @NotBlank(message = "Location is required")
	    private String location;
	    @NotBlank(message = "Company size is required")
	    private String companySize;
	    @NotBlank(message = "Logo URL is required")
	    private String logoUrl;
}
