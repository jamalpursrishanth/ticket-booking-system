package com.srishanth.ticketing.dto;

import com.srishanth.ticketing.entity.Booking;
import com.srishanth.ticketing.entity.Event;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * API response for a booking. Uses plain values instead of returning JPA
 * entities, so JSON serialization does not try to load lazy Hibernate proxies.
 */
public record BookingResponse(
        Long id,
        EventSummary event,
        String customerEmail,
        int quantity,
        BigDecimal totalAmount,
        Booking.BookingStatus status,
        Instant createdAt,
        Instant expiresAt
) {
    public static BookingResponse from(Booking booking) {
        Event event = booking.getEvent();
        EventSummary eventSummary = new EventSummary(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getStartsAt(),
                event.getCapacity(),
                event.getAvailableTickets(),
                event.getPrice(),
                event.getStatus()
        );

        return new BookingResponse(
                booking.getId(),
                eventSummary,
                booking.getCustomerEmail(),
                booking.getQuantity(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getExpiresAt()
        );
    }

    public record EventSummary(
            Long id,
            String title,
            String description,
            Instant startsAt,
            int capacity,
            int availableTickets,
            BigDecimal price,
            Event.EventStatus status
    ) {}
}
