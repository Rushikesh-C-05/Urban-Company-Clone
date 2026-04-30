package com.urbancompany.dto.request;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
public class BookingRequest {
    @NotNull
    @Positive
    private Long userId;

    @NotNull
    @Positive
    private Long providerId;

    @NotNull
    @Positive
    private Long serviceId;

    @NotNull
    @Positive
    private Long addressId;

    @NotNull
    @FutureOrPresent
    private LocalDate bookingDate;

    @NotNull
    private LocalTime bookingTime;

    @NotNull
    @Positive
    private BigDecimal totalPrice;
}
