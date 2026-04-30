package com.urbancompany.dto.response;


import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProviderServiceResponse {
    private Long providerId;
    private Long serviceId;
}
