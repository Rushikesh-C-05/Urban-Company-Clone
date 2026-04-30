package com.urbancompany.mapper;

import com.urbancompany.dto.response.ServiceCategoryResponse;
import com.urbancompany.model.ServiceCategory;
import org.springframework.stereotype.Component;

@Component
public class ServiceCategoryMapper {

    public ServiceCategoryResponse toResponse(ServiceCategory entity) {
        return ServiceCategoryResponse.builder()
                .categoryId(entity.getCategoryId())
                .categoryName(entity.getCategoryName())
                .description(entity.getDescription())
                .build();
    }
}