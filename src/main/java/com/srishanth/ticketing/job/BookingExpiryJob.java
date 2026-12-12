package com.srishanth.ticketing.job;

import com.srishanth.ticketing.entity.Booking;
import com.srishanth.ticketing.entity.Booking.BookingStatus;
import com.srishanth.ticketing.repository.BookingRepository;
import com.srishanth.ticketing.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class BookingExpiryJob {
    private static final Logger log = LoggerFactory.getLogger(BookingExpiryJob.class);
    private final BookingRepository bookings;
    private final BookingService service;

    public BookingExpiryJob(BookingRepository bookings, BookingService service) {
        this.bookings = bookings;
        this.service = service;
    }

    @Scheduled(fixedDelay = 60_000)
    public void releaseExpiredHolds() {
        for (Booking b : bookings.findByStatusAndExpiresAtBefore(BookingStatus.PENDING, Instant.now())) {
            service.expire(b.getId());
            log.info("Expired booking {}", b.getId());
        }
    }
}
