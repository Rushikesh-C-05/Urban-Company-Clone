package com.urbancompany.service;

import com.urbancompany.dto.request.AddressRequest;
import com.urbancompany.dto.response.AddressResponse;

public interface ProviderAddressService {

    AddressResponse getProviderAddress(String email);

    AddressResponse upsertProviderAddress(String email, AddressRequest request);
}
