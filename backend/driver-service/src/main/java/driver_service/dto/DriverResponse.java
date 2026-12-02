package driver_service.dto;

import java.util.List;

public record DriverResponse(
        Long id,
        String name,
        String phone,
        String licenseNumber,
        String vehicleType,
        String vehiclePlate,
        List<String> zones,
        boolean available,
        boolean active) {
}
