package com.srishanth.ticketing;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
