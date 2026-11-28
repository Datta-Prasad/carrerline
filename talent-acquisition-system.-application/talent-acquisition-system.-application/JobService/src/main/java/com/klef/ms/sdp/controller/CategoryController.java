package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.klef.ms.sdp.dto.CategoryRequest;
import com.klef.ms.sdp.dto.CategoryResponse;
import com.klef.ms.sdp.service.CategoryService;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService service;

    // Create category
    @PostMapping("/addcategory")
    public ResponseEntity<CategoryResponse> addcategory(
            @Valid @RequestBody CategoryRequest request) {

        return new ResponseEntity<>(service.addcategory(request),HttpStatus.CREATED);
    }
    // Get all categories
    @GetMapping("/displayall")
    public ResponseEntity<List<CategoryResponse>> getallcategory() {

        return ResponseEntity.ok(service.getallcategory());
    }

    // Get category by ID
    @GetMapping("/displaybyid/{id}")
    public ResponseEntity<CategoryResponse> getcategorybyid(
            @PathVariable long id) {

        return ResponseEntity.ok(service.getcategorybyid(id));
    }

    // Update category
    @PutMapping("/update/{id}")
    public ResponseEntity<CategoryResponse> updatecategory(@PathVariable long id,@Valid @RequestBody CategoryRequest request) {

        return ResponseEntity.ok(service.updatecategory(id, request));
    }

    // Delete category
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletebyid( @PathVariable long id) {

        return ResponseEntity.ok(service.deletebyid(id));
    }
}