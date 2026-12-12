package com.srishanth.ticketing.repository;

import com.srishanth.ticketing.entity.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    /** SELECT ... FOR UPDATE: serialises concurrent bookings of the same event. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    @Query("select e from Event e where e.status = 'ACTIVE' and lower(e.title) like lower(concat('%', :q, '%'))")
    Page<Event> search(@Param("q") String q, Pageable pageable);
}
