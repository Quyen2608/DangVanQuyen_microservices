package com.example.deliverymanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignmentRequest(
        @NotNull(message = "Mã đơn hàng không được để trống.") @Positive(message = "Mã đơn hàng phải lớn hơn 0.") Long deliveryId,
        @NotNull(message = "Mã tài xế không được để trống.") @Positive(message = "Mã tài xế phải lớn hơn 0.") Long driverId,
        @Positive(message = "Mã nhân viên phải lớn hơn 0.") Long employeeId,
        String status) {
}
