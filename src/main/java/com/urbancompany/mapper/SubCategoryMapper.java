package com.urbancompany.mapper;

import com.urbancompany.dto.response.SubCategoryResponse;
import com.urbancompany.model.SubCategory;
import org.springframework.stereotype.Component;

@Component
public class SubCategoryMapper {

    public SubCategoryResponse toResponse(SubCategory entity) {
        return SubCategoryResponse.builder()
                .subCategoryId(entity.getSubCategoryId())
                .categoryId(entity.getCategory().getCategoryId())
                .categoryName(entity.getCategory().getCategoryName())
                .subCategoryName(entity.getSubCategoryName())
                .description(entity.getDescription())
                .build();
    }
}
