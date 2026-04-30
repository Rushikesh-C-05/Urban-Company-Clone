package com.urbancompany.service.impl;

import com.urbancompany.dto.request.ProviderUpdateRequest;
import com.urbancompany.dto.response.ProviderResponse;
import com.urbancompany.exception.ConflictException;
import com.urbancompany.exception.ResourceNotFoundException;
import com.urbancompany.mapper.ProviderMapper;
import com.urbancompany.model.Provider;
import com.urbancompany.model.ProviderAvailability;
import com.urbancompany.model.ProviderServiceEntity;
import com.urbancompany.repository.ProviderAvailabilityRepository;
import com.urbancompany.repository.ProviderRepository;
import com.urbancompany.repository.ProviderServiceRepository;
import com.urbancompany.service.ProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.urbancompany.model.Provider.ProviderStatus.*;

@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

    private final ProviderRepository providerRepository;
    private final ProviderServiceRepository providerServiceRepository;
    private final ProviderAvailabilityRepository providerAvailabilityRepository;
    private final ProviderMapper providerMapper;

    // -------- Helper --------
    private Provider getProviderEntity(Long providerId) {
        return providerRepository.findById(providerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Provider not found with id: " + providerId));
    }

    // -------- Provider Profile --------
    @PreAuthorize("hasAnyRole('CUSTOMER','PROVIDER','ADMIN')")
    @Override
    public ProviderResponse getProviderById(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        return providerMapper.toResponse(provider);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @Override
    public List<ProviderResponse> getAllProviders() {

        List<Provider> providers = providerRepository.findAll();

        return providerMapper.toResponseList(providers);
    }

    @PreAuthorize("hasAnyRole('PROVIDER','ADMIN')")
    @Override
    public ProviderResponse updateProvider(Long providerId,
                                           ProviderUpdateRequest request) {

        Provider provider = getProviderEntity(providerId);

        providerMapper.updateProviderFromRequest(request, provider);

        providerRepository.save(provider);

        return providerMapper.toResponse(provider);
    }

    @PreAuthorize("hasAnyRole('PROVIDER','ADMIN')")
    @Override
    public void deleteProvider(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        providerRepository.delete(provider);
    }

    // -------- Status Management --------

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ProviderResponse approveProvider(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        provider.setStatus(APPROVED);

        providerRepository.save(provider);

        return providerMapper.toResponse(provider);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ProviderResponse rejectProvider(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        provider.setStatus(REJECTED);

        providerRepository.save(provider);

        return providerMapper.toResponse(provider);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ProviderResponse suspendProvider(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        provider.setStatus(SUSPENDED);

        providerRepository.save(provider);

        return providerMapper.toResponse(provider);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ProviderResponse activateProvider(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        provider.setActive(true);

        providerRepository.save(provider);

        return providerMapper.toResponse(provider);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ProviderResponse deactivateProvider(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        provider.setActive(false);

        providerRepository.save(provider);

        return providerMapper.toResponse(provider);
    }

    // -------- Availability --------

    @PreAuthorize("hasRole('PROVIDER')")
    @Override
    public ProviderAvailability updateAvailability(Long providerId,
                                                   ProviderAvailability.AvailabilityStatus status) {

        getProviderEntity(providerId);

        ProviderAvailability availability =
                providerAvailabilityRepository.findByProviderId(providerId)
                        .orElse(new ProviderAvailability());

        availability.setProviderId(providerId);
        availability.setStatus(status);
        availability.setUpdatedAt(LocalDateTime.now());

        return providerAvailabilityRepository.save(availability);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @Override
    public List<ProviderResponse> getAvailableProviders() {

        List<ProviderAvailability> availabilityList =
                providerAvailabilityRepository.findAll()
                        .stream()
                        .filter(a -> a.getStatus() ==
                                ProviderAvailability.AvailabilityStatus.AVAILABLE)
                        .toList();

        List<Long> providerIds =
                availabilityList.stream()
                        .map(ProviderAvailability::getProviderId)
                        .toList();

        List<Provider> providers = providerRepository.findAllById(providerIds);

        return providerMapper.toResponseList(providers);
    }

    // -------- Provider Services --------

    @PreAuthorize("hasRole('PROVIDER')")
    @Override
    public List<ProviderServiceEntity> getProviderServices(Long providerId) {

        getProviderEntity(providerId);

        return providerServiceRepository.findByProviderId(providerId);
    }

    @PreAuthorize("hasRole('PROVIDER')")
    @Override
    public ProviderServiceEntity addServiceToProvider(Long providerId, Long serviceId) {

        getProviderEntity(providerId);

        boolean exists = providerServiceRepository
                .existsByProviderIdAndServiceId(providerId, serviceId);

        if (exists) {
            throw new ConflictException("Provider already assigned to this service");
        }

        ProviderServiceEntity mapping = ProviderServiceEntity.builder()
                .providerId(providerId)
                .serviceId(serviceId)
                .build();

        return providerServiceRepository.save(mapping);
    }

    @PreAuthorize("hasRole('PROVIDER')")
    @Override
    public void removeServiceFromProvider(Long providerId, Long serviceId) {

        getProviderEntity(providerId);

        providerServiceRepository.deleteByProviderIdAndServiceId(providerId, serviceId);
    }

    // -------- Search --------

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @Override
    public List<ProviderResponse> searchProviders(Long serviceId) {

        List<ProviderServiceEntity> mappings =
                providerServiceRepository.findByServiceId(serviceId);

        List<Long> providerIds = mappings.stream()
                .map(ProviderServiceEntity::getProviderId)
                .toList();

        List<Provider> providers = providerRepository.findAllById(providerIds);

        return providerMapper.toResponseList(providers);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @Override
    public List<ProviderResponse> searchProvidersByLocation(String city) {

        List<Provider> providers = providerRepository.findByCityIgnoreCase(city);

        return providerMapper.toResponseList(providers);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    @Override
    public List<ProviderResponse> getTopRatedProviders() {

        List<Provider> providers = providerRepository.findAll()
                .stream()
                .sorted((p1, p2) -> Float.compare(p2.getRating(), p1.getRating()))
                .limit(10)
                .toList();

        return providerMapper.toResponseList(providers);
    }

    // -------- Ratings --------

    @PreAuthorize("hasAnyRole('CUSTOMER','PROVIDER','ADMIN')")
    @Override
    public Float getProviderRating(Long providerId) {

        Provider provider = getProviderEntity(providerId);

        return provider.getRating();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ProviderResponse updateProviderRating(Long providerId, Float rating) {

        Provider provider = getProviderEntity(providerId);

        provider.setRating(rating);

        providerRepository.save(provider);

        return providerMapper.toResponse(provider);
    }

    // -------- Stats --------

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public Map<String, Long> getProviderStats() {

        Map<String, Long> stats = new HashMap<>();

        stats.put("totalProviders", providerRepository.count());
        stats.put("approvedProviders", providerRepository.countByStatus(APPROVED));
        stats.put("pendingProviders", providerRepository.countByStatus(PENDING));
        stats.put("suspendedProviders", providerRepository.countByStatus(SUSPENDED));

        return stats;
    }
}

