package com.urbancompany.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubCategoryResponse {

    private Long subCategoryId;
    private Long categoryId;
    private String categoryName;
    private String subCategoryName;
    private String description;
}
