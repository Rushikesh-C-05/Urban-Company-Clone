package com.urbancompany.mapper;

import com.urbancompany.dto.response.ServiceResponse;
import com.urbancompany.model.ServiceEntity;
import org.springframework.stereotype.Component;

@Component
public class ServiceEntityMapper {

    public ServiceResponse toResponse(ServiceEntity entity) {
        return ServiceResponse.builder()
                .serviceId(entity.getServiceId())
                .subCategoryId(entity.getSubCategory().getSubCategoryId())
                .subCategoryName(entity.getSubCategory().getSubCategoryName())
                .serviceName(entity.getServiceName())
                .basePrice(entity.getBasePrice())
                .durationMinutes(entity.getDurationMinutes())
                .description(entity.getDescription())
                .build();
    }
}

