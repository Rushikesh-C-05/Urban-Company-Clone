package com.urbancompany.service.impl;


import com.urbancompany.model.Booking;
import com.urbancompany.repository.BookingRepository;
import com.urbancompany.repository.UserRepository;
import com.urbancompany.repository.ProviderRepository;
import com.urbancompany.repository.ServiceEntityRepository;
import com.urbancompany.repository.AddressRepository;
import com.urbancompany.service.BookingService;
import com.urbancompany.mapper.BookingMapper;
import com.urbancompany.dto.response.BookingResponse;
import com.urbancompany.dto.request.BookingRequest;
import com.urbancompany.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final UserRepository userRepository;
    private final ProviderRepository providerRepository;
    private final ServiceEntityRepository serviceEntityRepository;
    private final AddressRepository addressRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public BookingServiceImpl(
            BookingRepository bookingRepository,
            BookingMapper bookingMapper,
            UserRepository userRepository,
            ProviderRepository providerRepository,
            ServiceEntityRepository serviceEntityRepository,
            AddressRepository addressRepository,
            ApplicationEventPublisher eventPublisher) {
        this.bookingRepository = bookingRepository;
        this.bookingMapper = bookingMapper;
        this.userRepository = userRepository;
        this.providerRepository = providerRepository;
        this.serviceEntityRepository = serviceEntityRepository;
        this.addressRepository = addressRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest bookingRequest) {
        Booking booking = bookingMapper.toEntity(bookingRequest);
        booking.setUser(userRepository.findById(bookingRequest.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found")));
        booking.setProvider(providerRepository.findById(bookingRequest.getProviderId())
            .orElseThrow(() -> new ResourceNotFoundException("Provider not found")));
        booking.setService(serviceEntityRepository.findById(bookingRequest.getServiceId())
            .orElseThrow(() -> new ResourceNotFoundException("Service not found")));
        booking.setAddress(addressRepository.findById(bookingRequest.getAddressId())
            .orElseThrow(() -> new ResourceNotFoundException("Address not found")));
        booking.setStatus(Booking.BookingStatus.PENDING);
        Booking saved = bookingRepository.save(booking);
        // Build notification payload now while we're still in the transaction (lazy associations available)
        com.urbancompany.dto.request.BookingNotificationRequest notificationRequest =
                com.urbancompany.dto.request.BookingNotificationRequest.builder()
                        .providerEmail(saved.getProvider().getEmail())
                        .userName(saved.getUser().getName())
                        .userAddress(buildAddressString(saved.getAddress()))
                        .serviceName(saved.getService().getServiceName())
                        .timeSlot(saved.getBookingDate() + " " + saved.getBookingTime())
                        .build();

        // Publish event; listener will handle AFTER_COMMIT
        eventPublisher.publishEvent(new com.urbancompany.events.BookingCreatedEvent(notificationRequest));

        return bookingMapper.toResponse(saved);
    }

    private String buildAddressString(com.urbancompany.model.Address addr) {
        if (addr == null) return "";
        StringBuilder sb = new StringBuilder();
        if (addr.getStreet() != null) sb.append(addr.getStreet()).append(", ");
        if (addr.getCity() != null) sb.append(addr.getCity()).append(", ");
        if (addr.getState() != null) sb.append(addr.getState()).append(", ");
        if (addr.getPincode() != null) sb.append(addr.getPincode()).append(", ");
        if (addr.getCountry() != null) sb.append(addr.getCountry());
        return sb.toString().trim();
    }

    @Override
    public BookingResponse updateBookingStatus(Long bookingId, Booking.BookingStatus status) {
        Optional<Booking> optionalBooking = bookingRepository.findById(bookingId);
        if (optionalBooking.isPresent()) {
            Booking booking = optionalBooking.get();
            booking.setStatus(status);
            Booking saved = bookingRepository.save(booking);
            return bookingMapper.toResponse(saved);
        }
        throw new ResourceNotFoundException("Booking not found");
    }

    @Override
    public List<BookingResponse> getBookingsByUser(Long userId) {
        return bookingRepository.findByUser_UserId(userId)
                .stream()
                .map(bookingMapper::toResponse)
                .toList();
    }

    @Override

    public List<BookingResponse> getBookingsByProvider(Long providerId) {
        return bookingRepository.findByProvider_ProviderId(providerId)
                .stream()
                .map(bookingMapper::toResponse)
                .toList();
    }

    @Override

    public List<BookingResponse> getBookingsByDate(LocalDate date) {
        return bookingRepository.findByBookingDate(date)
                .stream()
                .map(bookingMapper::toResponse)
                .toList();
    }

    @Override
    public BookingResponse getBookingById(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return bookingMapper.toResponse(booking);
    }

    @Override
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);
        return bookingMapper.toResponse(saved);
    }
}

