package com.urbancompany.service;

import com.urbancompany.dto.request.ProviderUpdateRequest;
import com.urbancompany.dto.response.ProviderResponse;
import com.urbancompany.model.ProviderAvailability;
import com.urbancompany.model.ProviderServiceEntity;

import java.util.List;
import java.util.Map;

public interface ProviderService {

    ProviderResponse getProviderById(Long providerId);

    List<ProviderResponse> getAllProviders();

    ProviderResponse approveProvider(Long providerId);

    ProviderResponse updateProvider(Long providerId,
                                    ProviderUpdateRequest request);

    ProviderResponse rejectProvider(Long providerId);

    ProviderResponse suspendProvider(Long providerId);

    ProviderResponse activateProvider(Long providerId);

    ProviderAvailability updateAvailability(Long providerId,
                                            ProviderAvailability.AvailabilityStatus status);

    List<ProviderServiceEntity> getProviderServices(Long providerId);

    ProviderServiceEntity addServiceToProvider(Long providerId, Long serviceId);

    void removeServiceFromProvider(Long providerId, Long serviceId);

    List<ProviderResponse> searchProviders(Long serviceId);

    void deleteProvider(Long providerId);

    ProviderResponse deactivateProvider(Long providerId);

    List<ProviderResponse> getAvailableProviders();

    List<ProviderResponse> searchProvidersByLocation(String city);

    List<ProviderResponse> getTopRatedProviders();

    Float getProviderRating(Long providerId);

    ProviderResponse updateProviderRating(Long providerId, Float rating);

    Map<String, Long> getProviderStats();
}