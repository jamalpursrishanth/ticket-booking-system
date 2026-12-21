package com.srishanth.ticketing.service;

import com.srishanth.ticketing.dto.CreateEventRequest;
import com.srishanth.ticketing.entity.Event;
import com.srishanth.ticketing.exception.NotFoundException;
import com.srishanth.ticketing.repository.EventRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
    private final EventRepository events;

    public EventService(EventRepository events) { this.events = events; }

    @Transactional
    public Event create(CreateEventRequest r) {
        Event e = new Event();
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setStartsAt(r.startsAt());
        e.setCapacity(r.capacity());
        e.setAvailableTickets(r.capacity());
        e.setPrice(r.price());
        return events.save(e);
    }

    @Transactional(readOnly = true)
    public Page<Event> list(String q, int page, int size) {
        Pageable p = PageRequest.of(page, Math.min(size, 50), Sort.by("startsAt"));
        return events.search(q == null ? "" : q, p);
    }

    @Transactional(readOnly = true)
    public Event get(Long id) {
        return events.findById(id).orElseThrow(() -> new NotFoundException("Event " + id + " not found"));
    }

    @Transactional
    public void cancel(Long id) {
        Event e = events.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException("Event " + id + " not found"));
        e.setStatus(Event.EventStatus.CANCELLED);
    }
}
