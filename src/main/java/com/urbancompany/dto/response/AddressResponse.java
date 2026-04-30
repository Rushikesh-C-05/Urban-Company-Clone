package com.urbancompany.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressResponse {

    private Long addressId;
    private String userId;
    private String providerId;
    private String street;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private boolean defaultAddress;
}