package assignment_service.dto;

import java.time.Instant;

public record DeliveryAssignmentRequested(long deliveryId, String trackingCode, Instant requestedAt) {
}
