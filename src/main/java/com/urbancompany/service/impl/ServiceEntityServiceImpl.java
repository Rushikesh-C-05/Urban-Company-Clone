package com.urbancompany.service.impl;

import com.urbancompany.dto.request.ServiceRequest;
import com.urbancompany.dto.response.ServiceResponse;
import com.urbancompany.exception.DuplicateResourceException;
import com.urbancompany.exception.ResourceNotFoundException;
import com.urbancompany.mapper.ServiceEntityMapper;
import com.urbancompany.model.ServiceEntity;
import com.urbancompany.model.SubCategory;
import com.urbancompany.repository.ServiceEntityRepository;
import com.urbancompany.repository.SubCategoryRepository;
import com.urbancompany.service.ServiceEntityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ServiceEntityServiceImpl implements ServiceEntityService {

    private final ServiceEntityRepository serviceEntityRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final ServiceEntityMapper serviceEntityMapper;

    @Override
    public ServiceResponse createService(ServiceRequest request) {
        SubCategory subCategory = findSubCategoryById(request.getSubCategoryId());
        validateServiceNameUniqueness(request.getSubCategoryId(), request.getServiceName(), null);

        ServiceEntity serviceEntity = ServiceEntity.builder()
                .subCategory(subCategory)
                .serviceName(request.getServiceName().trim())
                .basePrice(request.getBasePrice())
                .durationMinutes(request.getDurationMinutes())
                .description(request.getDescription())
                .build();

        return serviceEntityMapper.toResponse(serviceEntityRepository.save(serviceEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponse> getServicesBySubCategoryId(Long subCategoryId) {
        if (!subCategoryRepository.existsById(subCategoryId)) {
            throw new ResourceNotFoundException("Subcategory not found with id: " + subCategoryId);
        }
        return serviceEntityRepository.findBySubCategorySubCategoryId(subCategoryId).stream()
                .map(serviceEntityMapper::toResponse)
                .toList();
    }

    @Override
    public ServiceResponse updateService(Long id, ServiceRequest request) {
        ServiceEntity serviceEntity = findServiceById(id);
        SubCategory subCategory = findSubCategoryById(request.getSubCategoryId());

        validateServiceNameUniqueness(request.getSubCategoryId(), request.getServiceName(), id);

        serviceEntity.setSubCategory(subCategory);
        serviceEntity.setServiceName(request.getServiceName().trim());
        serviceEntity.setBasePrice(request.getBasePrice());
        serviceEntity.setDurationMinutes(request.getDurationMinutes());
        serviceEntity.setDescription(request.getDescription());

        return serviceEntityMapper.toResponse(serviceEntityRepository.save(serviceEntity));
    }

    @Override
    public void deleteService(Long id) {
        serviceEntityRepository.delete(findServiceById(id));
    }

    private SubCategory findSubCategoryById(Long id) {
        return subCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subcategory not found with id: " + id));
    }

    private ServiceEntity findServiceById(Long id) {
        return serviceEntityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));
    }

    private void validateServiceNameUniqueness(Long subCategoryId, String serviceName, Long currentId) {
        serviceEntityRepository.findBySubCategorySubCategoryIdAndServiceNameIgnoreCase(subCategoryId, serviceName.trim())
                .filter(existing -> !existing.getServiceId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Service already exists with name: " + serviceName + " in subcategory id: " + subCategoryId);
                });
    }
}
