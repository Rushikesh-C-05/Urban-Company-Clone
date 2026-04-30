package com.urbancompany.repository;

import com.urbancompany.model.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {

    Optional<ServiceCategory> findByCategoryNameIgnoreCase(String categoryName);
}
