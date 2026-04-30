package com.urbancompany.controller;

import com.urbancompany.dto.request.ServiceCategoryRequest;
import com.urbancompany.dto.response.ApiResponse;
import com.urbancompany.dto.response.ServiceCategoryResponse;
import com.urbancompany.service.ServiceCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("categories")
@RequiredArgsConstructor
public class ServiceCategoryController {

    private final ServiceCategoryService serviceCategoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> createCategory(@Valid @RequestBody ServiceCategoryRequest request) {
        ServiceCategoryResponse response = serviceCategoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", response));
    }


    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceCategoryResponse>>> getAllCategories() {
        List<ServiceCategoryResponse> categories = serviceCategoryService.getAllCategories();
        return ResponseEntity.ok(
                ApiResponse.success("Categories fetched successfully", categories)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> getCategoryById(@PathVariable Long id) {
        ServiceCategoryResponse category = serviceCategoryService.getCategoryById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Category fetched successfully", category)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody ServiceCategoryRequest request) {
        ServiceCategoryResponse updatedCategory = serviceCategoryService.updateCategory(id, request);

        return ResponseEntity.ok(
                ApiResponse.success("Category updated successfully", updatedCategory)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        serviceCategoryService.deleteCategory(id);
        return ResponseEntity.ok(
                ApiResponse.success("Category deleted successfully", null)
        );
    }
}
