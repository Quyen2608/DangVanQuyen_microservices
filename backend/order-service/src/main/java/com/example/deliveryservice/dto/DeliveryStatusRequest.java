package com.example.deliveryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DeliveryStatusRequest(
        @NotBlank(message = "Trạng thái không được để trống")
        @Pattern(regexp = "(?i)PENDING|ASSIGNMENT_PENDING|ASSIGNED|PICKED_UP|IN_TRANSIT|DELIVERED|CANCELLED|FAILED",
                message = "Trạng thái không hợp lệ")
        String status,
        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note) {
}
