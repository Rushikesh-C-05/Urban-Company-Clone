package com.urbancompany.dto.response;

import com.urbancompany.model.Booking;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    private Long bookingId;
    private Long userId;
    private Long providerId;
    private Long serviceId;
    private Long addressId;
    private LocalDate bookingDate;
    private LocalTime bookingTime;
    private Booking.BookingStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
