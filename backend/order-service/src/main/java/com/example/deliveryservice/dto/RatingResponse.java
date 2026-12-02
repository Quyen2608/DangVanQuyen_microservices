package com.example.deliveryservice.dto;

import java.time.Instant;

public record RatingResponse(
        long id,
        long deliveryId,
        long customerId,
        Long driverId,
        int score,
        String comment,
        Instant createdAt) {
}
