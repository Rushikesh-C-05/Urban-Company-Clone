package com.urbancompany.config;

import com.urbancompany.filter.JwtAuthEntryPoint;
import com.urbancompany.filter.JwtAuthFilter;
import com.urbancompany.service.impl.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final JwtAuthEntryPoint jwtAuthEntryPoint;
    private final UserDetailsServiceImpl userDetailsService;
    private final CorsConfigurationSource corsConfigurationSource;

    private static final String[] PUBLIC_URLS = {
            "/auth/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/actuator/health",
            "/actuator/info"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jwtAuthEntryPoint)
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers(PUBLIC_URLS).permitAll()
                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                .requestMatchers("/provider/**").hasAnyRole("PROVIDER", "ADMIN")
                                .requestMatchers("/user/**").hasAnyRole("CUSTOMER", "ADMIN")
                                // Category APIs
                                .requestMatchers(HttpMethod.GET,
                                        "/categories/**",
                                        "/subcategories/**",
                                        "/services/**"
                                ).permitAll()
                                // Create APIs
                                .requestMatchers(HttpMethod.POST,
                                        "/categories/**",
                                        "/subcategories/**",
                                        "/services/**"
                                ).hasAnyRole("ADMIN", "PROVIDER")
                                // Update APIs
                                .requestMatchers(HttpMethod.PUT,
                                        "/categories/**",
                                        "/subcategories/**",
                                        "/services/**"
                                ).hasAnyRole("ADMIN", "PROVIDER")
                                // Delete APIs
                                .requestMatchers(HttpMethod.DELETE,
                                        "/categories/**",
                                        "/subcategories/**",
                                        "/services/**"
                                ).hasRole("ADMIN")
                                // Booking APIs
                                .requestMatchers(HttpMethod.POST, "/bookings").hasRole("CUSTOMER")
                                .requestMatchers(HttpMethod.PUT, "/bookings/*/cancel").hasRole("CUSTOMER")
                                .requestMatchers(HttpMethod.PUT, "/bookings/*/status").hasAnyRole("PROVIDER", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/bookings/*").hasAnyRole("CUSTOMER", "PROVIDER", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/bookings/user/*").hasAnyRole("CUSTOMER", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/bookings/provider/*").hasAnyRole("PROVIDER", "ADMIN")
                                .requestMatchers(HttpMethod.GET, "/bookings/date/*").hasAnyRole("PROVIDER", "ADMIN")

                                .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
