package com.urbancompany.repository;

import com.urbancompany.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser_UserId(Long userId);
    List<Booking> findByProvider_ProviderId(Long providerId);
    List<Booking> findByBookingDate(LocalDate bookingDate);
}
