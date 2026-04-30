package com.urbancompany.service.impl;

import com.urbancompany.dto.request.AddressRequest;
import com.urbancompany.dto.response.AddressResponse;
import com.urbancompany.exception.ConflictException;
import com.urbancompany.exception.ResourceNotFoundException;
import com.urbancompany.model.Address;
import com.urbancompany.model.User;
import com.urbancompany.repository.AddressRepository;
import com.urbancompany.repository.UserRepository;
import com.urbancompany.service.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AddressResponse createAddress(String email, AddressRequest request) {
        User user = getUserByEmail(email);
        String street = normalize(request.getStreet());
        String city = normalize(request.getCity());
        String state = normalize(request.getState());
        String pincode = request.getPincode().trim();
        String country = normalize(request.getCountry());

        if (addressRepository.existsByUserAndStreetIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndCountryIgnoreCase(
                user, street, city, state, pincode, country)) {
            throw new ConflictException("Address already exists for this user");
        }

        boolean isFirstAddress = !addressRepository.existsByUser(user);
        boolean shouldBeDefault = isFirstAddress || request.isDefaultAddress();

        if (shouldBeDefault) {
            addressRepository.clearDefaultAddressForUser(user);
        }

        Address address = Address.builder()
                .user(user)
                .provider(null)
                .defaultAddress(shouldBeDefault)
                .build();
        applyAddressFields(address, street, city, state, pincode, country);

        Address savedAddress = addressRepository.save(address);
        log.info("Address created for user {} with id {}", email, savedAddress.getAddressId());
        return mapToResponse(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getUserAddresses(String email) {
        User user = getUserByEmail(email);
        return addressRepository.findAllByUserOrderByDefaultAddressDescStreetAsc(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(String email, Long addressId) {
        User user = getUserByEmail(email);
        return mapToResponse(getAddressForUser(user, addressId));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(String email, Long addressId, AddressRequest request) {
        User user = getUserByEmail(email);
        Address address = getAddressForUser(user, addressId);
        String street = normalize(request.getStreet());
        String city = normalize(request.getCity());
        String state = normalize(request.getState());
        String pincode = request.getPincode().trim();
        String country = normalize(request.getCountry());

        if (addressRepository.existsByUserAndAddressIdNotAndStreetIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndCountryIgnoreCase(
                user, addressId, street, city, state, pincode, country)) {
            throw new ConflictException("Address already exists for this user");
        }

        applyAddressFields(address, street, city, state, pincode, country);

        if (request.isDefaultAddress()) {
            addressRepository.clearDefaultAddressForUser(user);
            address.setDefaultAddress(true);
        }

        Address savedAddress = addressRepository.save(address);
        log.info("Address {} updated for user {}", addressId, email);
        return mapToResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(String email, Long addressId) {
        User user = getUserByEmail(email);
        Address address = getAddressForUser(user, addressId);

        addressRepository.clearDefaultAddressForUser(user);
        address.setDefaultAddress(true);

        Address savedAddress = addressRepository.save(address);
        log.info("Address {} set as default for user {}", addressId, email);
        return mapToResponse(savedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(String email, Long addressId) {
        User user = getUserByEmail(email);
        Address address = getAddressForUser(user, addressId);
        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);

        if (wasDefault) {
            addressRepository.findAllByUserOrderByDefaultAddressDescStreetAsc(user)
                    .stream()
                    .findFirst()
                    .ifPresent(nextAddress -> {
                        nextAddress.setDefaultAddress(true);
                        addressRepository.save(nextAddress);
                    });
        }

        log.info("Address {} deleted for user {}", addressId, email);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private Address getAddressForUser(User user, Long addressId) {
        return addressRepository.findByAddressIdAndUser(addressId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));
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

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}