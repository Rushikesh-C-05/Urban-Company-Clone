package com.UrbanCompany.listener;

import com.urbancompany.dto.request.BookingNotificationRequest;
import com.urbancompany.events.BookingCreatedEvent;
import com.urbancompany.listener.NotificationEventListener;
import com.urbancompany.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class NotificationEventListenerTest {

    @Test
    void handleBookingCreatedInvokesNotificationService() {
        NotificationService notificationService = mock(NotificationService.class);
        NotificationEventListener listener = new NotificationEventListener(notificationService);

        BookingNotificationRequest request = BookingNotificationRequest.builder()
                .providerEmail("provider@example.com")
                .userName("Amit")
                .userAddress("221B Baker Street, Mumbai")
                .serviceName("AC Repair")
                .timeSlot("2026-03-20 10:30")
                .build();

        listener.handleBookingCreated(new BookingCreatedEvent(request));

        verify(notificationService, times(1)).sendBookingNotification(request);
    }

    @Test
    void handleBookingCreatedWithNullEventDoesNothing() {
        NotificationService notificationService = mock(NotificationService.class);
        NotificationEventListener listener = new NotificationEventListener(notificationService);

        listener.handleBookingCreated(null);

        verifyNoInteractions(notificationService);
    }

    @Test
    void handlerIsConfiguredForAfterCommitAndAsync() throws Exception {
        Method method = NotificationEventListener.class
                .getMethod("handleBookingCreated", BookingCreatedEvent.class);

        TransactionalEventListener transactionalEventListener =
                method.getAnnotation(TransactionalEventListener.class);

        assertNotNull(transactionalEventListener);
        assertEquals(TransactionPhase.AFTER_COMMIT, transactionalEventListener.phase());
        assertTrue(method.isAnnotationPresent(Async.class));
    }
}
