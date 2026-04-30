package com.urbancompany.dto.request;

import com.urbancompany.model.ProviderAvailability;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderAvailabilityRequest {

    @NotNull(message = "Availability status is required")
    private ProviderAvailability.AvailabilityStatus status;
}