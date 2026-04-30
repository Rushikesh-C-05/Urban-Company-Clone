package com.urbancompany.service;


import com.urbancompany.dto.request.ServiceRequest;
import com.urbancompany.dto.response.ServiceResponse;

import java.util.List;

public interface ServiceEntityService {

    ServiceResponse createService(ServiceRequest request);

    List<ServiceResponse> getServicesBySubCategoryId(Long subCategoryId);

    ServiceResponse updateService(Long id, ServiceRequest request);

    void deleteService(Long id);
}
