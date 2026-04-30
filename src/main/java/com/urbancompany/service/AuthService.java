package com.urbancompany.service;

import com.urbancompany.dto.request.LoginRequest;
import com.urbancompany.dto.request.ProviderRegisterRequest;
import com.urbancompany.dto.request.RegisterRequest;
import com.urbancompany.dto.response.AuthResponse;
import com.urbancompany.dto.response.UserResponse;

public interface AuthService {

    AuthResponse registerUser(RegisterRequest request);

    AuthResponse registerProvider(ProviderRegisterRequest request);

    AuthResponse loginUser(LoginRequest request);

    AuthResponse loginProvider(LoginRequest request);

    UserResponse getProfile(String email);
}
