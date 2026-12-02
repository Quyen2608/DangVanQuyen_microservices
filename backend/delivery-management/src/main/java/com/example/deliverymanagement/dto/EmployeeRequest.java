package com.example.deliverymanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmployeeRequest(
        @NotBlank(message = "Họ tên không được để trống.") String fullName,
        @NotBlank(message = "Email không được để trống.") @Email(message = "Email không hợp lệ.") String email,
        @NotBlank(message = "Số điện thoại không được để trống.") String phone,
        @NotBlank(message = "Chức vụ không được để trống.") String position) {
}
