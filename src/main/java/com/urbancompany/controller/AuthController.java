package com.urbancompany.controller;

import com.urbancompany.dto.request.LoginRequest;
import com.urbancompany.dto.request.ProviderRegisterRequest;
import com.urbancompany.dto.request.RegisterRequest;
import com.urbancompany.dto.response.ApiResponse;
import com.urbancompany.dto.response.AuthResponse;
import com.urbancompany.dto.response.UserResponse;
import com.urbancompany.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register & Login APIs")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new customer")
    public ResponseEntity<ApiResponse<AuthResponse>> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse data = authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", data));
    }

    @PostMapping("/provider/register")
    @Operation(summary = "Register a new service provider")
    public ResponseEntity<ApiResponse<AuthResponse>> registerProvider(
            @Valid @RequestBody ProviderRegisterRequest request) {

        AuthResponse data = authService.registerProvider(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Provider registered. Awaiting approval.", data));
    }

    @PostMapping("/login")
    @Operation(summary = "Customer login")
    public ResponseEntity<ApiResponse<AuthResponse>> loginUser(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse data = authService.loginUser(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", data));
    }

    @PostMapping("/provider/login")
    @Operation(summary = "Provider login")
    public ResponseEntity<ApiResponse<AuthResponse>> loginProvider(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse data = authService.loginProvider(request);
        return ResponseEntity.ok(ApiResponse.success("Provider login successful", data));
    }

    @GetMapping("/me")
    @Operation(summary = "Get logged-in user profile")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserResponse profile = authService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Profile fetched", profile));
    }
}
