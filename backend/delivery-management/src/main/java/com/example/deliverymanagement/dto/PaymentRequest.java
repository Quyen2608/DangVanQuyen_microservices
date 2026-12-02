package com.example.deliverymanagement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @NotNull(message = "Mã đơn hàng không được để trống.") @Positive(message = "Mã đơn hàng phải lớn hơn 0.") Long deliveryId,
        @NotNull(message = "Số tiền không được để trống.") @Positive(message = "Số tiền phải lớn hơn 0.") BigDecimal amount,
        @NotBlank(message = "Phương thức thanh toán không được để trống.") String method,
        String status) {
}
