package com.srishanth.ticketing.repository;

import com.srishanth.ticketing.entity.Booking;
import com.srishanth.ticketing.entity.Booking.BookingStatus;
import org.springframework.data.jpa.repository.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    java.util.Optional<Booking> findByIdForUpdate(Long id);

    List<Booking> findByStatusAndExpiresAtBefore(BookingStatus status, Instant cutoff);

    List<Booking> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);

    @Query("select coalesce(sum(b.totalAmount), 0) from Booking b where b.event.id = :eventId and b.status = 'CONFIRMED'")
    BigDecimal revenueForEvent(Long eventId);
}
