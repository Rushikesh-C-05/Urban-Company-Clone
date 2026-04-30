package com.urbancompany.service;

import com.urbancompany.dto.request.AddressRequest;
import com.urbancompany.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {

    AddressResponse createAddress(String email, AddressRequest request);

    List<AddressResponse> getUserAddresses(String email);

    AddressResponse getAddressById(String email, Long addressId);

    AddressResponse updateAddress(String email, Long addressId, AddressRequest request);

    AddressResponse setDefaultAddress(String email, Long addressId);

    void deleteAddress(String email, Long addressId);
}