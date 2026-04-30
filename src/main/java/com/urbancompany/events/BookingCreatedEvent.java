package com.urbancompany.events;

import com.urbancompany.dto.request.BookingNotificationRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookingCreatedEvent {
    private final BookingNotificationRequest notificationRequest;
}
