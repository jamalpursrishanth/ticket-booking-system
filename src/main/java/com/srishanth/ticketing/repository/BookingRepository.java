package com.srishanth.ticketing.repository;

import com.srishanth.ticketing.entity.Booking;
import com.srishanth.ticketing.entity.Booking.BookingStatus;
import org.springframework.data.jpa.repository.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByStatusAndExpiresAtBefore(BookingStatus status, Instant cutoff);

    List<Booking> findByCustomerEmailIgnoreCaseOrderByCreatedAtDesc(String customerEmail);

    @Query("select coalesce(sum(b.totalAmount), 0) from Booking b where b.event.id = :eventId and b.status = 'CONFIRMED'")
    BigDecimal revenueForEvent(Long eventId);
}
