package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.CategoryRequest;
import com.klef.ms.sdp.dto.CategoryResponse;

public interface CategoryService {

    CategoryResponse addcategory(CategoryRequest request);

    List<CategoryResponse> getallcategory();

    CategoryResponse getcategorybyid(long id);

    CategoryResponse updatecategory(long id, CategoryRequest request);

    String deletebyid(long id);
}