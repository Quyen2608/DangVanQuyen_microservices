package com.example.deliveryservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record DeliveryResponse(
        Long id,
        String trackingCode,
        long customerId,
        String pickupAddress,
        String deliveryAddress,
        BigDecimal weight,
        BigDecimal fee,
        String status,
        Instant createdAt,
        List<StatusEventResponse> history) {
}
