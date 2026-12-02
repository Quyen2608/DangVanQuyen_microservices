package com.example.deliverymanagement.dto;

public record DriverResponse(
        Long id,
        String fullName,
        String phone,
        String licenseNumber,
        String vehicleType,
        String vehiclePlate,
        boolean available,
        boolean active) {
}
