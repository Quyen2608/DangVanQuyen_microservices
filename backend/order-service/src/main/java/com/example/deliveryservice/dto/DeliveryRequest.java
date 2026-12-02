package com.example.deliveryservice.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DeliveryRequest(
        @NotNull(message = "Khách hàng không được để trống")
        @Positive(message = "Mã khách hàng phải lớn hơn 0")
        Long customerId,
        @NotBlank(message = "Địa chỉ lấy hàng không được để trống")
        @Size(max = 500, message = "Địa chỉ lấy hàng tối đa 500 ký tự")
        String pickupAddress,
        @NotBlank(message = "Địa chỉ giao hàng không được để trống")
        @Size(max = 500, message = "Địa chỉ giao hàng tối đa 500 ký tự")
        String deliveryAddress,
        @NotNull(message = "Khối lượng không được để trống")
        @DecimalMin(value = "0.01", message = "Khối lượng phải lớn hơn 0")
        @Digits(integer = 6, fraction = 2, message = "Khối lượng tối đa 6 chữ số nguyên và 2 chữ số thập phân")
        BigDecimal weight) {
}
