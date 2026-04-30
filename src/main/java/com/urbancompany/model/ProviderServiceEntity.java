package com.urbancompany.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "provider_services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long providerServiceId;

    @Column(nullable = false)
    private Long providerId;

    @Column(nullable = false)
    private Long serviceId;

    private LocalDateTime createdAt;
}