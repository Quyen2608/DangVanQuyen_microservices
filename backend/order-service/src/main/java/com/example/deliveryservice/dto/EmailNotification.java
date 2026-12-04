package com.example.deliveryservice.dto;

import java.time.Instant;

public record EmailNotification(String recipient, String subject, String message, Instant requestedAt) {
}
