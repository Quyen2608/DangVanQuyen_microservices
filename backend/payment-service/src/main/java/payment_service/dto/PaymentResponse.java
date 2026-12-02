package payment_service.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        long id,
        long deliveryId,
        long customerId,
        BigDecimal amount,
        String method,
        String status,
        Instant createdAt,
        Instant paidAt) {
}
