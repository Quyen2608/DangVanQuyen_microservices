package assignment_service.dto;

import java.time.Instant;

public record AssignmentResponse(long id, long deliveryId, long driverId, String status, Instant assignedAt) {
}
