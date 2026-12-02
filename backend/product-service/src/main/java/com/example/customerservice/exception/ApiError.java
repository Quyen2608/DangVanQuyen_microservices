package com.example.customerservice.exception;

import java.util.Map;

public record ApiError(String message, Map<String, String> errors) {
}
