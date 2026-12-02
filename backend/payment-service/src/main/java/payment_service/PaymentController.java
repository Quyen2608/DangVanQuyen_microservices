package payment_service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import jakarta.validation.Valid;
import payment_service.dto.PaymentRequest;
import payment_service.dto.PaymentResponse;
import payment_service.exception.BusinessRuleException;
import payment_service.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/payments")
@Transactional
public class PaymentController {
    private final PaymentRepository payments;
    private final RestClient deliveryClient;

    public PaymentController(PaymentRepository payments, RestClient.Builder builder,
            @Value("${services.delivery-url}") String deliveryUrl) {
        this.payments = payments;
        this.deliveryClient = builder.baseUrl(deliveryUrl).build();
    }

    @GetMapping
    public List<PaymentResponse> getPayments(@RequestParam(required = false) Long customerId) {
        List<PaymentEntity> all = customerId == null
                ? payments.findAll()
                : payments.findByCustomerIdOrderById(customerId);
        return all.stream().sorted(Comparator.comparing(PaymentEntity::getId))
                .map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PaymentResponse getPayment(@PathVariable long id) {
        return payments.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thanh toán: " + id));
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        String method = normalizeMethod(request.method());
        long customerId = getCustomerIdForDelivery(request.deliveryId());
        String status = "COD".equals(method) ? "COD_PENDING" : "PENDING";
        PaymentEntity entity = payments.save(new PaymentEntity(request.deliveryId(), customerId,
                request.amount(), method, status, Instant.now()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(entity));
    }

    @PutMapping("/{id}")
    public PaymentResponse updatePayment(@PathVariable long id, @Valid @RequestBody PaymentRequest request) {
        PaymentEntity entity = payments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thanh toán: " + id));
        String method = normalizeMethod(request.method());
        long customerId = getCustomerIdForDelivery(request.deliveryId());
        String status = "COD".equals(method) ? "COD_PENDING" : "PENDING";
        entity.update(request.deliveryId(), customerId, request.amount(), method, status);
        return toResponse(payments.save(entity));
    }

    @PatchMapping("/{id}/confirm")
    public PaymentResponse confirm(@PathVariable long id) {
        return setStatus(id, "PENDING", "PAID");
    }

    @PostMapping("/{id}/simulate-online")
    public PaymentResponse simulateOnline(@PathVariable long id) {
        PaymentEntity entity = getPaymentEntity(id);
        if (!"ONLINE".equals(entity.getMethod()) || !"PENDING".equals(entity.getStatus())) {
            throw new BusinessRuleException("Chỉ xác nhận được khoản thanh toán online đang chờ.");
        }
        entity.setStatus("PAID");
        return toResponse(payments.save(entity));
    }

    @PatchMapping("/{id}/reconcile-cod")
    public PaymentResponse reconcileCod(@PathVariable long id) {
        PaymentEntity entity = getPaymentEntity(id);
        if (!"COD".equals(entity.getMethod()) || !"COD_PENDING".equals(entity.getStatus())) {
            throw new BusinessRuleException("Chỉ đối soát được COD đang chờ.");
        }
        entity.setStatus("COD_RECONCILED");
        return toResponse(payments.save(entity));
    }

    @PostMapping("/{id}/refund")
    public PaymentResponse refund(@PathVariable long id) {
        return setStatus(id, "PAID", "REFUNDED");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable long id) {
        if (!payments.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy thanh toán: " + id);
        }
        payments.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private PaymentEntity getPaymentEntity(long id) {
        return payments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thanh toán: " + id));
    }

    private PaymentResponse setStatus(long id, String expected, String next) {
        PaymentEntity entity = getPaymentEntity(id);
        if (!expected.equals(entity.getStatus())) {
            throw new BusinessRuleException("Không thể chuyển trạng thái thanh toán từ "
                    + entity.getStatus() + " sang " + next + ".");
        }
        entity.setStatus(next);
        return toResponse(payments.save(entity));
    }

    private String normalizeMethod(String method) {
        String normalized = method.trim().toUpperCase(Locale.ROOT);
        if (!List.of("ONLINE", "COD").contains(normalized)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Phương thức thanh toán chỉ nhận ONLINE hoặc COD.");
        }
        return normalized;
    }

    private long getCustomerIdForDelivery(long deliveryId) {
        Map<?, ?> delivery = deliveryClient.get().uri("/api/deliveries/{id}", deliveryId)
                .retrieve().body(Map.class);
        if (delivery == null || !(delivery.get("customerId") instanceof Number customerId)) {
            throw new BusinessRuleException("Không xác định được khách hàng của đơn giao hàng.");
        }
        return customerId.longValue();
    }

    private PaymentResponse toResponse(PaymentEntity entity) {
        return new PaymentResponse(entity.getId(), entity.getDeliveryId(), entity.getCustomerId(),
                entity.getAmount(), entity.getMethod(), entity.getStatus(), entity.getCreatedAt(), entity.getPaidAt());
    }
}
