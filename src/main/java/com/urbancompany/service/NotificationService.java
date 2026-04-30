package com.urbancompany.service;

import com.urbancompany.dto.request.BookingNotificationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.notification.from-email:${MAIL_USERNAME:no-reply@urbancompany.local}}")
    private String fromEmail;

    public void sendBookingNotification(BookingNotificationRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(request.getProviderEmail());
        message.setSubject("New Service Booking Received");
        message.setText(buildEmailBody(request));

        mailSender.send(message);
    }

    private String buildEmailBody(BookingNotificationRequest request) {
        return "Hello Provider,\n\n"
                + "A new service booking has been placed.\n\n"
                + "User Name: " + request.getUserName() + "\n"
                + "User Address: " + request.getUserAddress() + "\n"
                + "Service Name: " + request.getServiceName() + "\n"
                + "Time Slot: " + request.getTimeSlot() + "\n\n"
                + "Please check your dashboard for more details.\n\n"
                + "Regards,\n"
                + "Urban Company Team";
    }
}
