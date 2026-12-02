package assignment_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignmentRequest(
        @NotNull(message = "Mã đơn giao hàng không được để trống")
        @Positive(message = "Mã đơn giao hàng phải lớn hơn 0")
        Long deliveryId,
        @NotNull(message = "Mã tài xế không được để trống")
        @Positive(message = "Mã tài xế phải lớn hơn 0")
        Long driverId) {
}
