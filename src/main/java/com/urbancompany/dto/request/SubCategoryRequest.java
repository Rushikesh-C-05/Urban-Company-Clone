package com.urbancompany.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubCategoryRequest {

    @NotNull(message = "Category id is required")
    private Long categoryId;

    @NotBlank(message = "Subcategory name is required")
    @Size(max = 100, message = "Subcategory name must be at most 100 characters")
    private String subCategoryName;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;
}