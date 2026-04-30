package com.urbancompany.mapper;

import com.urbancompany.model.Booking;
import com.urbancompany.dto.request.BookingRequest;
import com.urbancompany.dto.response.BookingResponse;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {
    public Booking toEntity(BookingRequest request) {
        return Booking.builder()
                .bookingDate(request.getBookingDate())
                .bookingTime(request.getBookingTime())
                .totalPrice(request.getTotalPrice())
                // Relations (user, provider, service, address) should be set in service layer
                .build();
    }

    public BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .bookingId(booking.getBookingId())
                .userId(booking.getUser() != null ? booking.getUser().getUserId() : null)
                .providerId(booking.getProvider() != null ? booking.getProvider().getProviderId() : null)
                .serviceId(booking.getService() != null ? booking.getService().getServiceId() : null)
                .addressId(booking.getAddress() != null ? booking.getAddress().getAddressId() : null)
                .bookingDate(booking.getBookingDate())
                .bookingTime(booking.getBookingTime())
                .status(booking.getStatus())
                .totalPrice(booking.getTotalPrice())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}
