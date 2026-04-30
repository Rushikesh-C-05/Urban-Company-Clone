package com.urbancompany.dto.response;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ProviderStatsResponse {
    private long totalProviders;
    private long approvedProviders;
    private long pendingProviders;
    private long suspendedProviders;
}
