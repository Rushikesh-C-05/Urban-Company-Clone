package com.urbancompany.service.impl;

import com.urbancompany.dto.request.AddressRequest;
import com.urbancompany.dto.response.AddressResponse;
import com.urbancompany.exception.ConflictException;
import com.urbancompany.exception.ResourceNotFoundException;
import com.urbancompany.model.Address;
import com.urbancompany.model.Provider;
import com.urbancompany.repository.AddressRepository;
import com.urbancompany.repository.ProviderRepository;
import com.urbancompany.service.ProviderAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProviderAddressServiceImpl implements ProviderAddressService {

    private final AddressRepository addressRepository;
    private final ProviderRepository providerRepository;

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getProviderAddress(String email) {
        Provider provider = getProviderByEmail(email);
        Address address = addressRepository.findByProvider(provider)
                .orElseThrow(() -> new ResourceNotFoundException("Provider address not found"));

        return mapToResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse upsertProviderAddress(String email, AddressRequest request) {
        Provider provider = getProviderByEmail(email);
        String street = normalize(request.getStreet());
        String city = normalize(request.getCity());
        String state = normalize(request.getState());
        String pincode = request.getPincode().trim();
        String country = normalize(request.getCountry());

        Address address = addressRepository.findByProvider(provider)
                .orElseGet(() -> Address.builder()
                        .provider(provider)
                        .user(null)
                        .defaultAddress(true)
                        .build());

        boolean isDifferentFromCurrent = address.getAddressId() == null
            || !street.equalsIgnoreCase(address.getStreet())
            || !city.equalsIgnoreCase(address.getCity())
            || !state.equalsIgnoreCase(address.getState())
            || !pincode.equals(address.getPincode())
            || !country.equalsIgnoreCase(address.getCountry());

        if (isDifferentFromCurrent
            && addressRepository.existsByProviderAndStreetIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndCountryIgnoreCase(
            provider, street, city, state, pincode, country)) {
            throw new ConflictException("Address already exists for this provider");
        }

        applyAddressFields(address, street, city, state, pincode, country);
        address.setDefaultAddress(true);

        Address savedAddress = addressRepository.save(address);
        log.info("Provider address saved for provider {}", email);
        return mapToResponse(savedAddress);
    }

    private Provider getProviderByEmail(String email) {
        return providerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found: " + email));
    }

    private void applyAddressFields(Address address,
                                    String street,
                                    String city,
                                    String state,
                                    String pincode,
                                    String country) {
        address.setStreet(street);
        address.setCity(city);
        address.setState(state);
        address.setPincode(pincode);
        address.setCountry(country);
    }

    private AddressResponse mapToResponse(Address address) {
        return AddressResponse.builder()
                .addressId(address.getAddressId())
                .userId(address.getUser() != null ? address.getUser().getUserId().toString() : null)
                .providerId(address.getProvider() != null ? address.getProvider().getProviderId().toString() : null)
                .street(address.getStreet())
                .city(address.getCity())
                .state(address.getState())
                .pincode(address.getPincode())
                .country(address.getCountry())
                .defaultAddress(address.isDefaultAddress())
                .build();
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}