package com.urbancompany.controller;

import com.urbancompany.dto.request.BookingNotificationRequest;
import com.urbancompany.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/booking")
    public ResponseEntity<Map<String, Object>> sendBookingNotification(
            @Valid @RequestBody BookingNotificationRequest request) {

        notificationService.sendBookingNotification(request);

        return ResponseEntity.ok()
                .body(Map.of(
                        "success", true,
                        "message", "Booking notification email sent successfully"
                ));
    }
}
