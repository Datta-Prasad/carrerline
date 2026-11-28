package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
public class CompanyResponse {
	private Long id ;
	private String name;
    private String description;
    private String website;
    private String industry;
    private String location;
    private String companySize;
    private String logoUrl;
	
}
