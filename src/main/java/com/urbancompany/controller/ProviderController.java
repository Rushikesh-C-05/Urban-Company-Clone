package com.urbancompany.controller;

import com.urbancompany.dto.request.ProviderUpdateRequest;
import com.urbancompany.dto.response.ApiResponse;
import com.urbancompany.dto.response.ProviderResponse;
import com.urbancompany.model.ProviderAvailability;
import com.urbancompany.model.ProviderServiceEntity;
import com.urbancompany.service.ProviderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/provider")
@RequiredArgsConstructor
@Tag(name = "Providers", description = "Provider management APIs")
public class ProviderController {

    private final ProviderService providerService;

    // ---------------- Provider Profile ----------------

    @GetMapping
    @Operation(summary = "Get all providers")
    public ResponseEntity<ApiResponse<List<ProviderResponse>>> getAllProviders() {

        List<ProviderResponse> data = providerService.getAllProviders();
        return ResponseEntity.ok(ApiResponse.success("Providers fetched successfully", data));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get provider by ID")
    public ResponseEntity<ApiResponse<ProviderResponse>> getProviderById(@PathVariable Long id) {

        ProviderResponse data = providerService.getProviderById(id);
        return ResponseEntity.ok(ApiResponse.success("Provider fetched successfully", data));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update provider profile")
    public ResponseEntity<ApiResponse<ProviderResponse>> updateProvider(
            @PathVariable Long id,
            @Valid @RequestBody ProviderUpdateRequest request) {

        ProviderResponse data = providerService.updateProvider(id, request);
        return ResponseEntity.ok(ApiResponse.success("Provider updated successfully", data));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete provider")
    public ResponseEntity<ApiResponse<Void>> deleteProvider(@PathVariable Long id) {

        providerService.deleteProvider(id);
        return ResponseEntity.ok(ApiResponse.success("Provider deleted successfully", null));
    }

    // ---------------- Provider Status ----------------

    @PutMapping("/{id}/approve")
    @Operation(summary = "Approve provider")
    public ResponseEntity<ApiResponse<ProviderResponse>> approveProvider(@PathVariable Long id) {

        ProviderResponse data = providerService.approveProvider(id);
        return ResponseEntity.ok(ApiResponse.success("Provider approved", data));
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Reject provider")
    public ResponseEntity<ApiResponse<ProviderResponse>> rejectProvider(@PathVariable Long id) {

        ProviderResponse data = providerService.rejectProvider(id);
        return ResponseEntity.ok(ApiResponse.success("Provider rejected", data));
    }

    @PutMapping("/{id}/suspend")
    @Operation(summary = "Suspend provider")
    public ResponseEntity<ApiResponse<ProviderResponse>> suspendProvider(@PathVariable Long id) {

        ProviderResponse data = providerService.suspendProvider(id);
        return ResponseEntity.ok(ApiResponse.success("Provider suspended", data));
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Activate provider")
    public ResponseEntity<ApiResponse<ProviderResponse>> activateProvider(@PathVariable Long id) {

        ProviderResponse data = providerService.activateProvider(id);
        return ResponseEntity.ok(ApiResponse.success("Provider activated", data));
    }

    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate provider")
    public ResponseEntity<ApiResponse<ProviderResponse>> deactivateProvider(@PathVariable Long id) {

        ProviderResponse data = providerService.deactivateProvider(id);
        return ResponseEntity.ok(ApiResponse.success("Provider deactivated", data));
    }

    // ---------------- Availability ----------------

    @PutMapping("/{id}/availability")
    @Operation(summary = "Update provider availability")
    public ResponseEntity<ApiResponse<ProviderAvailability>> updateAvailability(
            @PathVariable Long id,
            @RequestParam ProviderAvailability.AvailabilityStatus status) {

        ProviderAvailability data = providerService.updateAvailability(id, status);
        return ResponseEntity.ok(ApiResponse.success("Availability updated", data));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available providers")
    public ResponseEntity<ApiResponse<List<ProviderResponse>>> getAvailableProviders() {

        List<ProviderResponse> data = providerService.getAvailableProviders();
        return ResponseEntity.ok(ApiResponse.success("Available providers fetched", data));
    }

    // ---------------- Provider Services ----------------

    @PostMapping("/{id}/services")
    @Operation(summary = "Assign service to provider")
    public ResponseEntity<ApiResponse<ProviderServiceEntity>> addServiceToProvider(
            @PathVariable Long id,
            @RequestParam Long serviceId) {

        ProviderServiceEntity data = providerService.addServiceToProvider(id, serviceId);
        return ResponseEntity.ok(ApiResponse.success("Service assigned to provider", data));
    }

    @DeleteMapping("/{id}/services/{serviceId}")
    @Operation(summary = "Remove service from provider")
    public ResponseEntity<ApiResponse<Void>> removeServiceFromProvider(
            @PathVariable Long id,
            @PathVariable Long serviceId) {

        providerService.removeServiceFromProvider(id, serviceId);
        return ResponseEntity.ok(ApiResponse.success("Service removed from provider", null));
    }

    @GetMapping("/{id}/services")
    @Operation(summary = "Get provider services")
    public ResponseEntity<ApiResponse<List<ProviderServiceEntity>>> getProviderServices(@PathVariable Long id) {

        List<ProviderServiceEntity> data = providerService.getProviderServices(id);
        return ResponseEntity.ok(ApiResponse.success("Provider services fetched", data));
    }

    // ---------------- Search ----------------

    @GetMapping("/search")
    @Operation(summary = "Search providers by service")
    public ResponseEntity<ApiResponse<List<ProviderResponse>>> searchProviders(@RequestParam Long serviceId) {

        List<ProviderResponse> data = providerService.searchProviders(serviceId);
        return ResponseEntity.ok(ApiResponse.success("Providers fetched", data));
    }

    @GetMapping("/search/location")
    @Operation(summary = "Search providers by location")
    public ResponseEntity<ApiResponse<List<ProviderResponse>>> searchProvidersByLocation(@RequestParam String city) {

        List<ProviderResponse> data = providerService.searchProvidersByLocation(city);
        return ResponseEntity.ok(ApiResponse.success("Providers fetched by location", data));
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Get top rated providers")
    public ResponseEntity<ApiResponse<List<ProviderResponse>>> getTopRatedProviders() {

        List<ProviderResponse> data = providerService.getTopRatedProviders();
        return ResponseEntity.ok(ApiResponse.success("Top rated providers fetched", data));
    }

    // ---------------- Ratings ----------------

    @GetMapping("/{id}/rating")
    @Operation(summary = "Get provider rating")
    public ResponseEntity<ApiResponse<Float>> getProviderRating(@PathVariable Long id) {

        Float rating = providerService.getProviderRating(id);
        return ResponseEntity.ok(ApiResponse.success("Provider rating fetched", rating));
    }

    @PutMapping("/{id}/rating")
    @Operation(summary = "Update provider rating")
    public ResponseEntity<ApiResponse<ProviderResponse>> updateProviderRating(
            @PathVariable Long id,
            @RequestParam Float rating) {

        ProviderResponse data = providerService.updateProviderRating(id, rating);
        return ResponseEntity.ok(ApiResponse.success("Provider rating updated", data));
    }
}
