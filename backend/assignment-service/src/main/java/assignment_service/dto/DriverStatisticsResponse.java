package assignment_service.dto;

public record DriverStatisticsResponse(
        long driverId, long totalAssignments, long delivered, long failed, double successRate) {
}
