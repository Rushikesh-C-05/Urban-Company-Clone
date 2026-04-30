package com.UrbanCompany.service.impl;

import com.urbancompany.dto.request.BookingRequest;
import com.urbancompany.dto.response.BookingResponse;
import com.urbancompany.events.BookingCreatedEvent;
import com.urbancompany.mapper.BookingMapper;
import com.urbancompany.model.Address;
import com.urbancompany.model.Booking;
import com.urbancompany.model.Provider;
import com.urbancompany.model.ServiceEntity;
import com.urbancompany.model.User;
import com.urbancompany.repository.AddressRepository;
import com.urbancompany.repository.BookingRepository;
import com.urbancompany.repository.ProviderRepository;
import com.urbancompany.repository.ServiceEntityRepository;
import com.urbancompany.repository.UserRepository;
import com.urbancompany.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingServiceImplNotificationTest {

    @Test
    void createBookingPublishesBookingCreatedEventWithExpectedPayload() {
        BookingRepository bookingRepository = mock(BookingRepository.class);
        BookingMapper bookingMapper = mock(BookingMapper.class);
        UserRepository userRepository = mock(UserRepository.class);
        ProviderRepository providerRepository = mock(ProviderRepository.class);
        ServiceEntityRepository serviceEntityRepository = mock(ServiceEntityRepository.class);
        AddressRepository addressRepository = mock(AddressRepository.class);
        ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

        BookingServiceImpl bookingService = new BookingServiceImpl(
                bookingRepository,
                bookingMapper,
                userRepository,
                providerRepository,
                serviceEntityRepository,
                addressRepository,
                eventPublisher);

        BookingRequest request = new BookingRequest();
        request.setUserId(1L);
        request.setProviderId(2L);
        request.setServiceId(3L);
        request.setAddressId(4L);
        request.setBookingDate(LocalDate.now().plusDays(1));
        request.setBookingTime(LocalTime.of(10, 30));
        request.setTotalPrice(new BigDecimal("499.00"));

        Booking mapped = Booking.builder()
                .bookingDate(request.getBookingDate())
                .bookingTime(request.getBookingTime())
                .totalPrice(request.getTotalPrice())
                .build();

        User user = User.builder().userId(1L).name("Amit").email("amit@example.com").build();
        Provider provider = Provider.builder().providerId(2L).email("provider@example.com").name("Provider One").build();
        ServiceEntity serviceEntity = ServiceEntity.builder().serviceId(3L).serviceName("AC Repair").build();
        Address address = Address.builder()
                .addressId(4L)
                .street("221B Baker Street")
                .city("Mumbai")
                .state("Maharashtra")
                .pincode("400001")
                .country("India")
                .build();

        when(bookingMapper.toEntity(request)).thenReturn(mapped);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(providerRepository.findById(2L)).thenReturn(Optional.of(provider));
        when(serviceEntityRepository.findById(3L)).thenReturn(Optional.of(serviceEntity));
        when(addressRepository.findById(4L)).thenReturn(Optional.of(address));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setBookingId(100L);
            return b;
        });
        when(bookingMapper.toResponse(any(Booking.class)))
                .thenReturn(BookingResponse.builder().bookingId(100L).build());

        BookingResponse response = bookingService.createBooking(request);

        assertNotNull(response);
        assertEquals(100L, response.getBookingId());

        ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        BookingCreatedEvent event = assertInstanceOf(BookingCreatedEvent.class, eventCaptor.getValue());
        assertNotNull(event.getNotificationRequest());
        assertEquals("provider@example.com", event.getNotificationRequest().getProviderEmail());
        assertEquals("Amit", event.getNotificationRequest().getUserName());
        assertEquals("AC Repair", event.getNotificationRequest().getServiceName());
    }
}
