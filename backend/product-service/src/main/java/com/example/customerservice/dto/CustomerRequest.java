package com.example.customerservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank(message = "Tên khách hàng không được để trống")
        @Size(max = 120, message = "Tên khách hàng tối đa 120 ký tự")
        String name,
        @NotBlank(message = "Số điện thoại không được để trống")
        @Size(max = 30, message = "Số điện thoại tối đa 30 ký tự")
        @Pattern(regexp = "^[+0-9() .-]{8,30}$", message = "Số điện thoại không hợp lệ")
        String phone,
        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        @Size(max = 160, message = "Email tối đa 160 ký tự")
        String email,
        @NotBlank(message = "Địa chỉ không được để trống")
        @Size(max = 500, message = "Địa chỉ tối đa 500 ký tự")
        String address) {
}
