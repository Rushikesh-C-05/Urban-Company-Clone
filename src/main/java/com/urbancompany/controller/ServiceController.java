package com.urbancompany.controller;

import com.urbancompany.dto.request.ServiceRequest;
import com.urbancompany.dto.response.ApiResponse;
import com.urbancompany.dto.response.ServiceResponse;
import com.urbancompany.service.ServiceEntityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceEntityService serviceEntityService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ServiceResponse>> createService(@Valid @RequestBody ServiceRequest request) {
        ServiceResponse response = serviceEntityService.createService(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Service created successfully", response));
    }

    @GetMapping("/subcategories/{subCategoryId}/services")
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> getServicesBySubCategoryId(@PathVariable Long subCategoryId) {
        List<ServiceResponse> services =
                serviceEntityService.getServicesBySubCategoryId(subCategoryId);

        return ResponseEntity.ok(
                ApiResponse.success("Services fetched successfully", services)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceResponse>> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceRequest request) {
        ServiceResponse updatedService =
                serviceEntityService.updateService(id, request);

        return ResponseEntity.ok(
                ApiResponse.success("Service updated successfully", updatedService)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable Long id) {
        serviceEntityService.deleteService(id);
        return ResponseEntity.ok(
                ApiResponse.success("Service deleted successfully", null)
        );
    }
}

