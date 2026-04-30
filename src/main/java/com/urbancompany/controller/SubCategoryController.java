package com.urbancompany.controller;


import com.urbancompany.dto.request.SubCategoryRequest;
import com.urbancompany.dto.response.ApiResponse;
import com.urbancompany.dto.response.SubCategoryResponse;
import com.urbancompany.service.SubCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
    @RequestMapping("/subcategories")
    @RequiredArgsConstructor
    public class SubCategoryController {

        private final SubCategoryService subCategoryService;

        @PostMapping("/create")
        public ResponseEntity<ApiResponse<SubCategoryResponse>> createSubCategory(@Valid @RequestBody SubCategoryRequest request) {
            SubCategoryResponse response = subCategoryService.createSubCategory(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("SubCategory created successfully", response));
        }

        @GetMapping("/categories/{categoryId}/subcategories")
        public ResponseEntity<ApiResponse<List<SubCategoryResponse>>> getSubCategoriesByCategoryId(@PathVariable Long categoryId) {
            List<SubCategoryResponse> subCategories =
                    subCategoryService.getSubCategoriesByCategoryId(categoryId);

            return ResponseEntity.ok(
                    ApiResponse.success("SubCategories fetched successfully", subCategories)
            );
        }

        @PutMapping("/{id}")
        public ResponseEntity<ApiResponse<SubCategoryResponse>> updateSubCategory(
                @PathVariable Long id,
                @Valid @RequestBody SubCategoryRequest request) {
            SubCategoryResponse updated =
                    subCategoryService.updateSubCategory(id, request);

            return ResponseEntity.ok(
                    ApiResponse.success("SubCategory updated successfully", updated)
            );
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponse<Void>> deleteSubCategory(@PathVariable Long id) {
            subCategoryService.deleteSubCategory(id);

            return ResponseEntity.ok(
                    ApiResponse.success("SubCategory deleted successfully", null)
            );
        }
    }

