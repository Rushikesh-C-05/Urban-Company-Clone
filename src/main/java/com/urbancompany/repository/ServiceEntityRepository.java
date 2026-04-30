package com.urbancompany.repository;

import com.urbancompany.model.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceEntityRepository extends JpaRepository<ServiceEntity, Long> {

    List<ServiceEntity> findBySubCategorySubCategoryId(Long subCategoryId);

    Optional<ServiceEntity> findBySubCategorySubCategoryIdAndServiceNameIgnoreCase(Long subCategoryId, String serviceName);
}

