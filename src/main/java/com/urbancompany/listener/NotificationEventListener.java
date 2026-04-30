package com.urbancompany.listener;

import com.urbancompany.events.BookingCreatedEvent;
import com.urbancompany.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListener {

    private final NotificationService notificationService;

    @Autowired
    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleBookingCreated(BookingCreatedEvent event) {
        if (event == null || event.getNotificationRequest() == null) return;
        try {
            notificationService.sendBookingNotification(event.getNotificationRequest());
        } catch (Exception ex) {
            // swallow or log — do not affect transaction
        }
    }
}
