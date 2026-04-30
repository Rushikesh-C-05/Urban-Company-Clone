package com.urbancompany.service;


import com.urbancompany.dto.request.ServiceCategoryRequest;
import com.urbancompany.dto.response.ServiceCategoryResponse;

import java.util.List;

public interface ServiceCategoryService {

    ServiceCategoryResponse createCategory(ServiceCategoryRequest request);

    List<ServiceCategoryResponse> getAllCategories();

    ServiceCategoryResponse getCategoryById(Long id);

    ServiceCategoryResponse updateCategory(Long id, ServiceCategoryRequest request);

    void deleteCategory(Long id);
}
