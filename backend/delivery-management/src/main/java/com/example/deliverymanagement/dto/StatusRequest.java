package com.example.deliverymanagement.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusRequest(@NotBlank(message = "Trạng thái không được để trống.") String status) {
}
