package com.urbancompany.service;

import com.urbancompany.model.Booking;
import com.urbancompany.dto.request.BookingRequest;
import com.urbancompany.dto.response.BookingResponse;
import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    BookingResponse createBooking(BookingRequest bookingRequest);
    BookingResponse updateBookingStatus(Long bookingId, Booking.BookingStatus status);
    List<BookingResponse> getBookingsByUser(Long userId);
    List<BookingResponse> getBookingsByProvider(Long providerId);
    List<BookingResponse> getBookingsByDate(LocalDate date);
    BookingResponse getBookingById(Long bookingId);
    BookingResponse cancelBooking(Long bookingId);
}
