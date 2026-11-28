package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.CompanyRequest;
import com.klef.ms.sdp.dto.CompanyResponse;
import com.klef.ms.sdp.entity.Company;
import com.klef.ms.sdp.service.CompanyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/company")
public class CompanyController {

    @Autowired
    private CompanyService service;

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PostMapping("/addcompany")
    public ResponseEntity<CompanyResponse> addcompany(@Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(service.addcompany(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<CompanyResponse> updatecompany(@RequestBody CompanyRequest request, @PathVariable long id) {
        return ResponseEntity.ok(service.updatecompany(id, request));
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<Company>> displayall() {
        return ResponseEntity.ok(service.getallcompany());
    }

    @GetMapping("/displaybyid/{id}")
    public ResponseEntity<CompanyResponse> displaybyid(@PathVariable long id) {
        return ResponseEntity.ok(service.getcompanybyid(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping({"/delete", "/delete/{id}"})
    public ResponseEntity<String> delete(
            @PathVariable(value = "id", required = false) Long pathId,
            @RequestParam(value = "id", required = false) Long paramId) {
        long targetId = pathId != null ? pathId : (paramId != null ? paramId : 0L);
        return ResponseEntity.ok(service.deletebyid(targetId));
    }
}
