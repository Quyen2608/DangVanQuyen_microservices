package payment_service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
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
    public List<Payment> getPayments(@RequestParam(required = false) Long customerId) {
        List<PaymentEntity> all = customerId == null ? payments.findAll() : payments.findByCustomerIdOrderById(customerId);
        return all.stream().sorted(Comparator.comparing(PaymentEntity::getId)).map(this::toPayment).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPayment(@PathVariable long id) {
        return payments.findById(id).map(this::toPayment).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createPayment(@RequestBody PaymentRequest request) {
        if (request == null || request.deliveryId() < 1 || request.amount() == null
                || request.amount().signum() <= 0 || request.method() == null) {
            return ResponseEntity.badRequest().build();
        }
        String method = request.method().trim().toUpperCase(Locale.ROOT);
        if (!List.of("ONLINE", "COD").contains(method)) return ResponseEntity.badRequest().build();
        try {
            Map<?, ?> delivery = deliveryClient.get().uri("/api/deliveries/{id}", request.deliveryId())
                    .retrieve().body(Map.class);
            if (delivery == null || !(delivery.get("customerId") instanceof Number customerId)) {
                return ResponseEntity.badRequest().build();
            }
            String status = "COD".equals(method) ? "COD_PENDING" : "PENDING";
            PaymentEntity entity = payments.save(new PaymentEntity(request.deliveryId(), customerId.longValue(),
                    request.amount(), method, status, Instant.now()));
            return ResponseEntity.status(201).body(toPayment(entity));
        } catch (HttpClientErrorException.NotFound exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePayment(@PathVariable long id, @RequestBody PaymentRequest request) {
        if (request == null || request.deliveryId() < 1 || request.amount() == null
                || request.amount().signum() <= 0 || request.method() == null) {
            return ResponseEntity.badRequest().build();
        }
        PaymentEntity entity = payments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        String method = request.method().trim().toUpperCase(Locale.ROOT);
        if (!List.of("ONLINE", "COD").contains(method)) return ResponseEntity.badRequest().build();
        try {
            Map<?, ?> delivery = deliveryClient.get().uri("/api/deliveries/{id}", request.deliveryId())
                    .retrieve().body(Map.class);
            if (delivery == null || !(delivery.get("customerId") instanceof Number customerId)) {
                return ResponseEntity.badRequest().build();
            }
            String status = "COD".equals(method) ? "COD_PENDING" : "PENDING";
            entity.update(request.deliveryId(), customerId.longValue(), request.amount(), method, status);
        } catch (HttpClientErrorException.NotFound exception) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(toPayment(payments.save(entity)));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<Payment> confirm(@PathVariable long id) {
        return setStatus(id, "PENDING", "PAID");
    }

    @PostMapping("/{id}/simulate-online")
    public ResponseEntity<Payment> simulateOnline(@PathVariable long id) {
        PaymentEntity entity = payments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!"ONLINE".equals(entity.getMethod()) || !"PENDING".equals(entity.getStatus())) {
            return ResponseEntity.unprocessableEntity().build();
        }
        entity.setStatus("PAID");
        return ResponseEntity.ok(toPayment(payments.save(entity)));
    }

    @PatchMapping("/{id}/reconcile-cod")
    public ResponseEntity<Payment> reconcileCod(@PathVariable long id) {
        PaymentEntity entity = payments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!"COD".equals(entity.getMethod()) || !"COD_PENDING".equals(entity.getStatus())) {
            return ResponseEntity.unprocessableEntity().build();
        }
        entity.setStatus("COD_RECONCILED");
        return ResponseEntity.ok(toPayment(payments.save(entity)));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<Payment> refund(@PathVariable long id) {
        return setStatus(id, "PAID", "REFUNDED");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable long id) {
        if (!payments.existsById(id)) return ResponseEntity.notFound().build();
        payments.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<Payment> setStatus(long id, String expected, String next) {
        PaymentEntity entity = payments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!expected.equals(entity.getStatus())) return ResponseEntity.unprocessableEntity().build();
        entity.setStatus(next);
        return ResponseEntity.ok(toPayment(payments.save(entity)));
    }
    private Payment toPayment(PaymentEntity entity) {
        return new Payment(entity.getId(), entity.getDeliveryId(), entity.getCustomerId(), entity.getAmount(),
                entity.getMethod(), entity.getStatus(), entity.getCreatedAt(), entity.getPaidAt());
    }
    public record Payment(long id, long deliveryId, long customerId, BigDecimal amount, String method,
            String status, Instant createdAt, Instant paidAt) {}
    public record PaymentRequest(long deliveryId, BigDecimal amount, String method) {}
}
