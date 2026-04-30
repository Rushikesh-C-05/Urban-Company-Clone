package com.urbancompany.repository;

import com.urbancompany.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {

    Optional<Provider> findByEmail(String email);

    Optional<Provider> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    List<Provider> findByStatus(Provider.ProviderStatus status);

    Long countByStatus(Provider.ProviderStatus providerStatus);
    List<Provider> findByCityIgnoreCase(String city);
    List<Provider> findByCityIgnoreCaseAndAreaIgnoreCase(String city, String area);
}
