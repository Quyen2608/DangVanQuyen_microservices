package com.example.deliverymanagement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DeliveryRequest(
        @NotNull(message = "Mã khách hàng không được để trống.") @Positive(message = "Mã khách hàng phải lớn hơn 0.") Long customerId,
        @NotBlank(message = "Địa chỉ lấy hàng không được để trống.") String pickupAddress,
        @NotBlank(message = "Địa chỉ giao hàng không được để trống.") String destinationAddress,
        @NotNull(message = "Khối lượng không được để trống.") @DecimalMin(value = "0.01", message = "Khối lượng phải lớn hơn 0.") BigDecimal weightKg) {
}
