package com.urbancompany.repository;

import com.urbancompany.model.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

    List<SubCategory> findByCategoryCategoryId(Long categoryId);

    Optional<SubCategory> findByCategoryCategoryIdAndSubCategoryNameIgnoreCase(Long categoryId, String subCategoryName);
}

