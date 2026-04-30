package com.urbancompany.service.impl;

import com.urbancompany.dto.request.SubCategoryRequest;
import com.urbancompany.dto.response.SubCategoryResponse;
import com.urbancompany.exception.DuplicateResourceException;
import com.urbancompany.exception.ResourceNotFoundException;
import com.urbancompany.mapper.SubCategoryMapper;
import com.urbancompany.model.ServiceCategory;
import com.urbancompany.model.SubCategory;
import com.urbancompany.repository.ServiceCategoryRepository;
import com.urbancompany.repository.SubCategoryRepository;
import com.urbancompany.service.SubCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubCategoryServiceImpl implements SubCategoryService {

    private final SubCategoryRepository subCategoryRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final SubCategoryMapper subCategoryMapper;

    @Override
    public SubCategoryResponse createSubCategory(SubCategoryRequest request) {
        ServiceCategory category = findCategoryById(request.getCategoryId());
        validateSubCategoryNameUniqueness(request.getCategoryId(), request.getSubCategoryName(), null);

        SubCategory subCategory = SubCategory.builder()
                .category(category)
                .subCategoryName(request.getSubCategoryName().trim())
                .description(request.getDescription())
                .build();

        return subCategoryMapper.toResponse(subCategoryRepository.save(subCategory));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubCategoryResponse> getSubCategoriesByCategoryId(Long categoryId) {
        if (!serviceCategoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        return subCategoryRepository.findByCategoryCategoryId(categoryId).stream()
                .map(subCategoryMapper::toResponse)
                .toList();
    }

    @Override
    public SubCategoryResponse updateSubCategory(Long id, SubCategoryRequest request) {
        SubCategory subCategory = findSubCategoryById(id);
        ServiceCategory category = findCategoryById(request.getCategoryId());

        validateSubCategoryNameUniqueness(request.getCategoryId(), request.getSubCategoryName(), id);

        subCategory.setCategory(category);
        subCategory.setSubCategoryName(request.getSubCategoryName().trim());
        subCategory.setDescription(request.getDescription());

        return subCategoryMapper.toResponse(subCategoryRepository.save(subCategory));
    }

    @Override
    public void deleteSubCategory(Long id) {
        subCategoryRepository.delete(findSubCategoryById(id));
    }

    private ServiceCategory findCategoryById(Long categoryId) {
        return serviceCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    private SubCategory findSubCategoryById(Long id) {
        return subCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subcategory not found with id: " + id));
    }

    private void validateSubCategoryNameUniqueness(Long categoryId, String subCategoryName, Long currentId) {
        subCategoryRepository.findByCategoryCategoryIdAndSubCategoryNameIgnoreCase(categoryId, subCategoryName.trim())
                .filter(existing -> !existing.getSubCategoryId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Subcategory already exists with name: " + subCategoryName + " in category id: " + categoryId);
                });
    }
}

