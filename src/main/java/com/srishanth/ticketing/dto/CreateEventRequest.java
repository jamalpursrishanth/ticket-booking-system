package com.srishanth.ticketing.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public record CreateEventRequest(
        @NotBlank String title,
        String description,
        @NotNull @Future Instant startsAt,
        @Min(1) int capacity,
        @NotNull @DecimalMin("0.00") BigDecimal price) {}
