package com.klef.ms.sdp.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.CategoryRequest;
import com.klef.ms.sdp.dto.CategoryResponse;
import com.klef.ms.sdp.entity.Category;
import com.klef.ms.sdp.exception.ResourceNotFoundException;

import com.klef.ms.sdp.repository.JobCategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final JobCategoryRepository repo;

    @Override
    public CategoryResponse addcategory(CategoryRequest request) {

        Category cat = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        return mapToResponse(repo.save(cat));
    }

    @Override
    public List<CategoryResponse> getallcategory() {

        return repo.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryResponse getcategorybyid(long id) {

        Category cat = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id : " + id));

        return mapToResponse(cat);
    }

    @Override
    public CategoryResponse updatecategory(
            long id,
            CategoryRequest request) {

        Optional<Category> optional = repo.findById(id);

        if (optional.isPresent()) {

            Category cat = optional.get();

            cat.setName(request.getName());
            cat.setDescription(request.getDescription());

            return mapToResponse(repo.save(cat));

        } else {

            throw new ResourceNotFoundException(
                    "Category not found with id : " + id);
        }
    }

    @Override
    public String deletebyid(long id) {

        if (repo.existsById(id)) {

            repo.deleteById(id);

            return "Category successfully deleted";

        } else {

            throw new ResourceNotFoundException(
                    "Category not found with id : " + id);
        }
    }

    public CategoryResponse mapToResponse(Category category) {

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}