
package com.srishanth.ticketing.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.srishanth.ticketing.dto.BookingResponse;
import com.srishanth.ticketing.dto.CreateBookingRequest;
import com.srishanth.ticketing.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse reserve(
            @Valid @RequestBody CreateBookingRequest req,
            Principal principal) {

        return service.reserve(req, principal.getName());
    }

    @GetMapping("/me")
    public java.util.List<BookingResponse> mine(Principal principal) {
        return service.listMine(principal.getName());
    }

    @GetMapping("/{id}")
    public BookingResponse get(
            @PathVariable Long id,
            Principal principal) {

        return service.find(id, principal.getName());
    }

    @PostMapping("/{id}/confirm")
    public BookingResponse confirm(
            @PathVariable Long id,
            Principal principal) {

        return service.confirm(id, principal.getName());
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(
            @PathVariable Long id,
            Principal principal) {

        return service.cancel(id, principal.getName());
    }
}
