package payment_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @NotNull(message = "Mã đơn giao hàng không được để trống")
        @Positive(message = "Mã đơn giao hàng phải lớn hơn 0")
        Long deliveryId,
        @NotNull(message = "Số tiền không được để trống")
        @DecimalMin(value = "0.01", message = "Số tiền phải lớn hơn 0")
        @Digits(integer = 10, fraction = 2, message = "Số tiền tối đa 10 chữ số nguyên và 2 chữ số thập phân")
        BigDecimal amount,
        @NotBlank(message = "Phương thức thanh toán không được để trống")
        @Pattern(regexp = "(?i)ONLINE|COD", message = "Phương thức chỉ nhận ONLINE hoặc COD")
        String method) {
}
