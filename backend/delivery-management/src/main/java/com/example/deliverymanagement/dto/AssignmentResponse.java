package com.example.deliverymanagement.dto;

import java.time.LocalDateTime;

public record AssignmentResponse(
        Long id,
        Long deliveryId,
        String trackingCode,
        Long driverId,
        String driverName,
        Long employeeId,
        String employeeName,
        String status,
        LocalDateTime assignedAt) {
}
