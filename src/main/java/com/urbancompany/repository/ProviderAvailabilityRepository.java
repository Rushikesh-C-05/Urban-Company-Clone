package com.urbancompany.repository;

import com.urbancompany.model.ProviderAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProviderAvailabilityRepository extends JpaRepository<ProviderAvailability, Long> {

    Optional<ProviderAvailability> findByProviderId(Long providerId);

}