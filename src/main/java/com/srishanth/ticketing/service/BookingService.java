
package com.srishanth.ticketing.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.srishanth.ticketing.dto.BookingResponse;
import com.srishanth.ticketing.dto.CreateBookingRequest;
import com.srishanth.ticketing.entity.Booking;
import com.srishanth.ticketing.entity.Booking.BookingStatus;
import com.srishanth.ticketing.entity.Event;
import com.srishanth.ticketing.exception.ConflictException;
import com.srishanth.ticketing.exception.NotFoundException;
import com.srishanth.ticketing.repository.BookingRepository;
import com.srishanth.ticketing.repository.EventRepository;

@Service
public class BookingService {

    private final EventRepository events;
    private final BookingRepository bookings;
    private final Duration holdDuration;

    public BookingService(
            EventRepository events,
            BookingRepository bookings,
            @Value("${booking.hold-minutes}") long holdMinutes) {
        this.events = events;
        this.bookings = bookings;
        this.holdDuration = Duration.ofMinutes(holdMinutes);
    }

    @Transactional
    public BookingResponse reserve(CreateBookingRequest req, String customerEmail) {

        Event event = events.findByIdForUpdate(req.eventId())
                .orElseThrow(() ->
                        new NotFoundException("Event " + req.eventId() + " not found"));

        if (event.getStatus() != Event.EventStatus.ACTIVE)
            throw new ConflictException("Event is not open for booking");

        if (!event.getStartsAt().isAfter(Instant.now()))
            throw new ConflictException("Event has already started");

        if (event.getAvailableTickets() < req.quantity())
            throw new ConflictException(
                    "Only " + event.getAvailableTickets() + " tickets left");

        event.setAvailableTickets(
                event.getAvailableTickets() - req.quantity());

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setCustomerEmail(customerEmail);
        booking.setQuantity(req.quantity());
        booking.setTotalAmount(
                event.getPrice().multiply(BigDecimal.valueOf(req.quantity())));
        booking.setExpiresAt(Instant.now().plus(holdDuration));

        Booking saved = bookings.save(booking);
        return BookingResponse.from(saved);
    }

    @Transactional
    public BookingResponse confirm(Long id, String customerEmail) {

        Booking booking = lockBooking(id);
        verifyOwner(booking, customerEmail);

        if (booking.getStatus() != BookingStatus.PENDING)
            throw new ConflictException("Booking is " + booking.getStatus());

        if (booking.getExpiresAt().isBefore(Instant.now()))
            throw new ConflictException("Booking hold has expired");

        Event event = events.findByIdForUpdate(booking.getEvent().getId()).orElseThrow();
        if (event.getStatus() != Event.EventStatus.ACTIVE || !event.getStartsAt().isAfter(Instant.now()))
            throw new ConflictException("Event is no longer open");
        booking.setStatus(BookingStatus.CONFIRMED);
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse cancel(Long id, String customerEmail) {

        Booking booking = lockBooking(id);
        verifyOwner(booking, customerEmail);

        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.EXPIRED)
            return BookingResponse.from(booking);

        releaseTickets(booking);
        booking.setStatus(BookingStatus.CANCELLED);
        return BookingResponse.from(booking);
    }

    @Transactional
    public void expire(Long id) {

        Booking booking = lockBooking(id);

        if (booking.getStatus() != BookingStatus.PENDING)
            return;

        releaseTickets(booking);
        booking.setStatus(BookingStatus.EXPIRED);
    }

    @Transactional(readOnly = true)
    public BookingResponse find(Long id, String customerEmail) {

        Booking booking = findEntity(id);
        verifyOwner(booking, customerEmail);

        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public java.util.List<BookingResponse> listMine(String customerEmail) {
        return bookings.findByCustomerEmailOrderByCreatedAtDesc(customerEmail)
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    private void verifyOwner(Booking booking, String customerEmail) {

        if (!booking.getCustomerEmail().equals(customerEmail)) {
            throw new AccessDeniedException(
                    "You are not allowed to access this booking");
        }
    }

    private void releaseTickets(Booking booking) {

        Event event = events.findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow();

        event.setAvailableTickets(
                event.getAvailableTickets() + booking.getQuantity());
    }

    private Booking lockBooking(Long id) {
        return bookings.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Booking " + id + " not found"));
    }

    private Booking findEntity(Long id) {

        return bookings.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Booking " + id + " not found"));
    }
}
