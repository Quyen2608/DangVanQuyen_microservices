package com.example.deliverymanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeliveryResponse(
        Long id,
        String trackingCode,
        Long customerId,
        String customerName,
        String pickupAddress,
        String destinationAddress,
        BigDecimal weightKg,
        BigDecimal fee,
        String status,
        LocalDateTime createdAt) {
}
