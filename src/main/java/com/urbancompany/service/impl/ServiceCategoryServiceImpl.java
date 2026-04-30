package com.urbancompany.service.impl;

import com.urbancompany.dto.request.ServiceCategoryRequest;
import com.urbancompany.dto.response.ServiceCategoryResponse;
import com.urbancompany.exception.DuplicateResourceException;
import com.urbancompany.exception.ResourceNotFoundException;
import com.urbancompany.mapper.ServiceCategoryMapper;
import com.urbancompany.model.ServiceCategory;
import com.urbancompany.repository.ServiceCategoryRepository;
import com.urbancompany.service.ServiceCategoryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ServiceCategoryServiceImpl implements ServiceCategoryService {

    private final ServiceCategoryRepository serviceCategoryRepository;
    private final ServiceCategoryMapper serviceCategoryMapper;

    @Override
    public ServiceCategoryResponse  createCategory(ServiceCategoryRequest request) {
        validateCategoryNameUniqueness(request.getCategoryName(), null);
        ServiceCategory category = ServiceCategory.builder()
                .categoryName(request.getCategoryName().trim())
                .description(request.getDescription())
                .build();
        return serviceCategoryMapper.toResponse(serviceCategoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceCategoryResponse> getAllCategories() {
        return serviceCategoryRepository.findAll().stream()
                .map(serviceCategoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceCategoryResponse getCategoryById(Long id) {
        return serviceCategoryMapper.toResponse(findCategoryById(id));
    }

    @Override
    public ServiceCategoryResponse updateCategory(Long id, ServiceCategoryRequest request) {
        ServiceCategory category = findCategoryById(id);
        validateCategoryNameUniqueness(request.getCategoryName(), id);
        category.setCategoryName(request.getCategoryName().trim());
        category.setDescription(request.getDescription());
        return serviceCategoryMapper.toResponse(serviceCategoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {
        serviceCategoryRepository.delete(findCategoryById(id));
    }

    private ServiceCategory findCategoryById(Long id) {
        return serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private void validateCategoryNameUniqueness(String categoryName, Long currentId) {
        serviceCategoryRepository.findByCategoryNameIgnoreCase(categoryName.trim())
                .filter(existing -> !existing.getCategoryId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Category already exists with name: " + categoryName);
                });
    }
}

