package com.klef.ms.sdp.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.CompanyRequest;
import com.klef.ms.sdp.dto.CompanyResponse;
import com.klef.ms.sdp.entity.Company;

public interface CompanyService {
   CompanyResponse addcompany(CompanyRequest request);
   List<Company> getallcompany();
   CompanyResponse getcompanybyid(long id);
   CompanyResponse updatecompany(long id,CompanyRequest request);
   String deletebyid(long id);

}
