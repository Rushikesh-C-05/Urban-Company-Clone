package com.urbancompany.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingNotificationRequest {

    @NotBlank(message = "Provider email is required")
    @Email(message = "Provider email must be valid")
    private String providerEmail;

    @NotBlank(message = "User name is required")
    private String userName;

    @NotBlank(message = "User address is required")
    private String userAddress;

    @NotBlank(message = "Service name is required")
    private String serviceName;

    @NotBlank(message = "Time slot is required")
    private String timeSlot;
}
