package com.urbancompany.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ServiceCategoryResponse {

    private Long categoryId;
    private String categoryName;
    private String description;
}
