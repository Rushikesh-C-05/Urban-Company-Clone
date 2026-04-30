
package com.urbancompany.controller;


import com.urbancompany.model.Booking;
import com.urbancompany.service.BookingService;
import com.urbancompany.dto.request.BookingRequest;
import com.urbancompany.dto.response.BookingResponse;
import com.urbancompany.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/bookings")
@Tag(name = "Bookings", description = "Booking management APIs")
public class BookingController {

    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    
    @PostMapping
    @Operation(summary = "Create a new booking")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
        @Valid @RequestBody BookingRequest bookingRequest) {
        BookingResponse created = bookingService.createBooking(bookingRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success("Booking created successfully", created));
    }

    
    @PutMapping("/{id}/status")
    @Operation(summary = "Update booking status")
    public ResponseEntity<ApiResponse<BookingResponse>> updateStatus(@PathVariable Long id, 
        @RequestParam Booking.BookingStatus status) {
        BookingResponse updated = bookingService.updateBookingStatus(id, status);
        return ResponseEntity.ok(
            ApiResponse.success("Booking status updated successfully", updated));
    }

    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get bookings by user ID")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getByUser(
        @PathVariable Long userId) {
        List<BookingResponse> bookings = bookingService.getBookingsByUser(userId);
        return ResponseEntity.ok(
            ApiResponse.success("Bookings fetched successfully", bookings));
    }

    
    @GetMapping("/provider/{providerId}")
    @Operation(summary = "Get bookings by provider ID")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getByProvider(
        @PathVariable Long providerId) {
        List<BookingResponse> bookings = bookingService.getBookingsByProvider(providerId);
        return ResponseEntity.ok(
            ApiResponse.success("Bookings fetched successfully", bookings));
    }

    
    @GetMapping("/date/{date}")
    @Operation(summary = "Get bookings by date (yyyy-mm-dd)")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getByDate(
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<BookingResponse> bookings = bookingService.getBookingsByDate(date);
        return ResponseEntity.ok(
            ApiResponse.success("Bookings fetched successfully", bookings));
    }

    
    @GetMapping("/{id}")
    @Operation(summary = "Get booking by booking ID")
    public ResponseEntity<ApiResponse<BookingResponse>> getById(@PathVariable Long id) {
        BookingResponse booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(
            ApiResponse.success("Booking fetched successfully", booking));
    }

    
    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel a booking by ID")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(@PathVariable Long id) {
        BookingResponse cancelled = bookingService.cancelBooking(id);
        return ResponseEntity.ok(
            ApiResponse.success("Booking cancelled successfully", cancelled));
    }
}
