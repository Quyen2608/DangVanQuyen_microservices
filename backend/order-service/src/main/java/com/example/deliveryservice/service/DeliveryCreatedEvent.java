package com.example.deliveryservice.service;

import java.time.Instant;

public record DeliveryCreatedEvent(long deliveryId, String trackingCode, Instant createdAt) {
}
