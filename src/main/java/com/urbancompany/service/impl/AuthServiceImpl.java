package com.urbancompany.service.impl;

import com.urbancompany.dto.request.LoginRequest;
import com.urbancompany.dto.request.ProviderRegisterRequest;
import com.urbancompany.dto.request.RegisterRequest;
import com.urbancompany.dto.response.AuthResponse;
import com.urbancompany.dto.response.UserResponse;
import com.urbancompany.exception.ConflictException;
import com.urbancompany.exception.ResourceNotFoundException;
import com.urbancompany.model.Provider;
import com.urbancompany.model.User;
import com.urbancompany.repository.ProviderRepository;
import com.urbancompany.repository.UserRepository;
import com.urbancompany.service.AuthService;
import com.urbancompany.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final ProviderRepository providerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    @Override
    @Transactional
    public AuthResponse registerUser(RegisterRequest request) {
        log.info("Registering customer: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail()) ||
                providerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered: " + request.getEmail());
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new ConflictException("Phone already registered: " + request.getPhone());
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail().toLowerCase().trim())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : User.Role.CUSTOMER)
                .build();

        user = userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail(), "ROLE_" + user.getRole().name());

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    @Override
    @Transactional
    public AuthResponse registerProvider(ProviderRegisterRequest request) {
        log.info("Registering provider: {}", request.getEmail());

        if (providerRepository.existsByEmail(request.getEmail()) ||
                userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered: " + request.getEmail());
        }
        if (providerRepository.existsByPhone(request.getPhone())) {
            throw new ConflictException("Phone already registered: " + request.getPhone());
        }

        Provider provider = Provider.builder()
                .name(request.getName())
                .email(request.getEmail().toLowerCase().trim())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .serviceType(request.getServiceType())
                .city(request.getCity())
                .area(request.getArea())
                .status(Provider.ProviderStatus.PENDING)
                .build();

        provider = providerRepository.save(provider);

        String token = jwtUtil.generateToken(provider.getEmail(), "ROLE_PROVIDER");

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(provider.getProviderId())
                .name(provider.getName())
                .email(provider.getEmail())
                .role("PROVIDER")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse loginUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive()) {
            throw new BadCredentialsException("Account is deactivated");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail(), "ROLE_" + user.getRole().name());

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }


    @Override
    @Transactional(readOnly = true)
    public AuthResponse loginProvider(LoginRequest request) {
        Provider provider = providerRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!provider.isActive()) {
            throw new BadCredentialsException("Account is deactivated");
        }
        if (!passwordEncoder.matches(request.getPassword(), provider.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(provider.getEmail(), "ROLE_PROVIDER");

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(provider.getProviderId())
                .name(provider.getName())
                .email(provider.getEmail())
                .role("PROVIDER")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
