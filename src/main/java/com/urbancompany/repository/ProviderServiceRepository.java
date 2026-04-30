package com.urbancompany.repository;

import com.urbancompany.model.ProviderServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProviderServiceRepository extends JpaRepository<ProviderServiceEntity, Long> {

    List<ProviderServiceEntity> findByProviderId(Long providerId);

    List<ProviderServiceEntity> findByServiceId(Long serviceId);

    void deleteByProviderIdAndServiceId(Long providerId, Long serviceId);

    boolean existsByProviderIdAndServiceId(Long providerId, Long serviceId);
}