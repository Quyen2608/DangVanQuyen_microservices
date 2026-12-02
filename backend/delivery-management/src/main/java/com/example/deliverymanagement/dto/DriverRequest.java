package com.example.deliverymanagement.dto;

import jakarta.validation.constraints.NotBlank;

public record DriverRequest(
        @NotBlank(message = "Họ tên không được để trống.") String fullName,
        @NotBlank(message = "Số điện thoại không được để trống.") String phone,
        @NotBlank(message = "Số giấy phép lái xe không được để trống.") String licenseNumber,
        @NotBlank(message = "Loại phương tiện không được để trống.") String vehicleType,
        @NotBlank(message = "Biển số xe không được để trống.") String vehiclePlate,
        Boolean available,
        Boolean active) {
}
