package com.urbancompany.controller;

import com.urbancompany.dto.request.AddressRequest;
import com.urbancompany.dto.response.AddressResponse;
import com.urbancompany.dto.response.ApiResponse;
import com.urbancompany.service.ProviderAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/provider/address")
@RequiredArgsConstructor
@Tag(name = "Provider Address", description = "Manage provider address")
public class ProviderAddressController {

    private final ProviderAddressService providerAddressService;

    @GetMapping
    @Operation(summary = "Get logged-in provider address")
    public ResponseEntity<ApiResponse<AddressResponse>> getProviderAddress(
            @AuthenticationPrincipal UserDetails userDetails) {

        AddressResponse response = providerAddressService.getProviderAddress(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Provider address fetched successfully", response));
    }

    @PutMapping
    @Operation(summary = "Create or update logged-in provider address")
    public ResponseEntity<ApiResponse<AddressResponse>> upsertProviderAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddressRequest request) {

        AddressResponse response = providerAddressService.upsertProviderAddress(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Provider address saved successfully", response));
    }
}
