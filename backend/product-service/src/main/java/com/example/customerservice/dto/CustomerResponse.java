package com.example.customerservice.dto;

import java.util.List;

public record CustomerResponse(
        Long id,
        String name,
        String phone,
        String email,
        String address,
        List<String> addresses) {
}
