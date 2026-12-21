package com.srishanth.ticketing.controller;

import com.srishanth.ticketing.dto.CreateEventRequest;
import com.srishanth.ticketing.entity.Event;
import com.srishanth.ticketing.service.EventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {
    private final EventService service;

    public EventController(EventService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@Valid @RequestBody CreateEventRequest req) { return service.create(req); }

    @GetMapping
    public Page<Event> list(@RequestParam(required = false) String q,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size) {
        if (page < 0 || size < 1)
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination");
        return service.list(q, page, size);
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) { return service.get(id); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) { service.cancel(id); }
}
