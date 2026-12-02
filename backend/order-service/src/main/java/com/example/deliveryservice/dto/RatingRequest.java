package com.example.deliveryservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RatingRequest(
        @NotNull(message = "Mã khách hàng không được để trống")
        @Positive(message = "Mã khách hàng phải lớn hơn 0")
        Long customerId,
        @Min(value = 1, message = "Điểm đánh giá thấp nhất là 1")
        @Max(value = 5, message = "Điểm đánh giá cao nhất là 5")
        int score,
        @Size(max = 1000, message = "Nhận xét tối đa 1000 ký tự")
        String comment,
        @Positive(message = "Mã tài xế phải lớn hơn 0")
        Long driverId) {
}
