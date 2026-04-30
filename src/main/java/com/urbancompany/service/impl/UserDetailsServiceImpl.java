package com.urbancompany.service.impl;

import com.urbancompany.model.Provider;
import com.urbancompany.model.User;
import com.urbancompany.repository.ProviderRepository;
import com.urbancompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService, PasswordEncoder {

    private final UserRepository userRepository;
    private final ProviderRepository providerRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        return userRepository.findByEmail(email)
                .map(this::mapUserToDetails)
                .orElseGet(() ->
                        providerRepository.findByEmail(email)
                                .map(this::mapProviderToDetails)
                                .orElseThrow(() ->
                                        new UsernameNotFoundException(
                                                "No account found with email: " + email)
                                )
                );
    }

    private UserDetails mapUserToDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                ))
                .accountLocked(!user.isActive())
                .disabled(!user.isActive())
                .build();
    }

    private UserDetails mapProviderToDetails(Provider provider) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(provider.getEmail())
                .password(provider.getPassword())
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_PROVIDER")
                ))
                .accountLocked(!provider.isActive())
                .disabled(!provider.isActive())
                .build();
    }

    @Override
    public String encode(CharSequence rawPassword) {
        return "";
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return false;
    }
}
