package assignment_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ResultRequest(
        @NotBlank(message = "Kết quả giao hàng không được để trống")
        @Pattern(regexp = "(?i)DELIVERED|FAILED", message = "Kết quả chỉ nhận DELIVERED hoặc FAILED")
        String status) {
}
