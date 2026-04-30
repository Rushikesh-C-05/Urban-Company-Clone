package com.urbancompany.dto.response;

import com.urbancompany.model.Provider;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderResponse {

    private Long providerId;
    private String name;
    private String email;
    private String phone;
    private String serviceType;
    private String city;
    private String area;
    private Provider.ProviderStatus status;
    private Float rating;
    private boolean active;

}