package com.example.deliverymanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long deliveryId,
        String trackingCode,
        BigDecimal amount,
        String method,
        String status,
        LocalDateTime paidAt,
        LocalDateTime createdAt) {
}
