package com.example.deliveryservice.dto;

import java.time.Instant;

public record StatusEventResponse(String status, String note, Instant createdAt) {
}
