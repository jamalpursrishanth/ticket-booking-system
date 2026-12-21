package com.srishanth.ticketing;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.security.access.AccessDeniedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.srishanth.ticketing.dto.CreateBookingRequest;
import com.srishanth.ticketing.dto.CreateEventRequest;
import com.srishanth.ticketing.entity.Event;
import com.srishanth.ticketing.exception.ConflictException;
import com.srishanth.ticketing.repository.EventRepository;
import com.srishanth.ticketing.service.BookingService;
import com.srishanth.ticketing.service.EventService;

@SpringBootTest
class BookingConcurrencyTest {

    @Autowired EventService eventService;
    @Autowired BookingService bookingService;
    @Autowired EventRepository eventRepository;

    private Event concert() {
        return eventService.create(new CreateEventRequest("Show", "Live",
                Instant.now().plus(1, ChronoUnit.DAYS), 5, BigDecimal.TEN));
    }

    @Test
    void cancellationRestoresInventoryOnlyOnce() throws Exception {
        var event = concert();
        var booking = bookingService.reserve(new CreateBookingRequest(event.getId(), 2), "me@test.com");
        var pool = Executors.newFixedThreadPool(8);
        var start = new CountDownLatch(1);
        try {
            var results = new java.util.ArrayList<java.util.concurrent.Future<?>>();
            for (int i = 0; i < 8; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return bookingService.cancel(booking.id(), "me@test.com");
                }));
            }
            start.countDown();
            for (var result : results) result.get(15, TimeUnit.SECONDS);
            assertEquals(5, eventService.get(event.getId()).getAvailableTickets());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void separateAccountsCannotShareBookings() {
        var booking = bookingService.reserve(new CreateBookingRequest(concert().getId(), 1), "Alex@test.com");
        assertTrue(bookingService.listMine("alex@test.com").isEmpty());
        assertThrows(AccessDeniedException.class, () -> bookingService.cancel(booking.id(), "alex@test.com"));
    }

    @Test
    void cancelledEventRejectsConfirmation() {
        var event = concert();
        var hold = bookingService.reserve(new CreateBookingRequest(event.getId(), 1), "a@test.com");
        eventService.cancel(event.getId());
        assertThrows(ConflictException.class, () -> bookingService.confirm(hold.id(), "a@test.com"));
    }

    @Test
    void neverOversellsUnderConcurrentLoad() throws Exception {
        Event event = eventService.create(new CreateEventRequest(
                "Concert", "test", Instant.now().plus(7, ChronoUnit.DAYS), 20, new BigDecimal("50.00")));

        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            final int n = i;
            pool.submit(() -> {
                try {
                    start.await();
                    bookingService.reserve(
    new CreateBookingRequest(event.getId(), 1),
    "u" + n + "@mail.com"
);
                    success.incrementAndGet();
                } catch (ConflictException ex) {
                    rejected.incrementAndGet();
                } catch (Exception ignored) { }
            });
        }
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        assertEquals(20, success.get());
        assertEquals(30, rejected.get());
        assertEquals(0, eventRepository.findById(event.getId()).orElseThrow().getAvailableTickets());
    }
}
