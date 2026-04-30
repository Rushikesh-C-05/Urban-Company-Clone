package com.urbancompany.service;

import com.urbancompany.dto.request.SubCategoryRequest;
import com.urbancompany.dto.response.SubCategoryResponse;

import java.util.List;

public interface SubCategoryService {

    SubCategoryResponse createSubCategory(SubCategoryRequest request);

    List<SubCategoryResponse> getSubCategoriesByCategoryId(Long categoryId);

    SubCategoryResponse updateSubCategory(Long id, SubCategoryRequest request);

    void deleteSubCategory(Long id);
}
