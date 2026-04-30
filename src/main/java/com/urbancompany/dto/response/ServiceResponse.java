package com.urbancompany.dto.response;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ServiceResponse {

    private Long serviceId;
    private Long subCategoryId;
    private String subCategoryName;
    private String serviceName;
    private BigDecimal basePrice;
    private Integer durationMinutes;
    private String description;
}
