package com.example.deliveryservice.controller;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.entity.DeliveryStatusEventEntity;
import com.example.deliveryservice.service.DeliveryService;

@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin(origins = "*")
@Transactional
public class DeliveryController {
    private final DeliveryService deliveries;

    public DeliveryController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping
    public List<Delivery> getDeliveries() {
        return deliveries.findAll().stream().sorted(Comparator.comparing(DeliveryEntity::getId))
                .map(this::toDelivery).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Delivery> getDelivery(@PathVariable long id) {
        return deliveries.findById(id).map(this::toDelivery).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/tracking/{trackingCode}")
    public ResponseEntity<Delivery> track(@PathVariable String trackingCode) {
        return deliveries.findByTrackingCode(trackingCode).map(this::toDelivery).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createDelivery(@RequestBody DeliveryRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        DeliveryEntity saved = deliveries.create(request.customerId(), request.pickupAddress().trim(),
                request.deliveryAddress().trim(), request.weight());
        return ResponseEntity.status(201).body(toDelivery(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDelivery(@PathVariable long id, @RequestBody DeliveryRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        DeliveryEntity entity = deliveries.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!"PENDING".equals(entity.getStatus())) {
            return ResponseEntity.unprocessableEntity().body("Chỉ sửa được đơn đang chờ xử lý.");
        }
        entity = deliveries.update(entity, request.customerId(), request.pickupAddress().trim(),
                request.deliveryAddress().trim(), request.weight());
        return ResponseEntity.ok(toDelivery(entity));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        DeliveryEntity entity = deliveries.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        String status = request == null || request.status() == null
                ? "" : request.status().trim().toUpperCase(Locale.ROOT);
        if (!List.of("PENDING", "ASSIGNED", "PICKED_UP", "IN_TRANSIT", "DELIVERED", "CANCELLED", "FAILED")
                .contains(status)) {
            return ResponseEntity.badRequest().build();
        }
        if (List.of("DELIVERED", "CANCELLED").contains(entity.getStatus())) {
            return ResponseEntity.unprocessableEntity().body("Đơn đã kết thúc, không thể đổi trạng thái.");
        }
        entity = deliveries.updateStatus(entity, status, request.note());
        return ResponseEntity.ok(toDelivery(entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDelivery(@PathVariable long id) {
        DeliveryEntity entity = deliveries.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!"PENDING".equals(entity.getStatus())) return ResponseEntity.unprocessableEntity().build();
        deliveries.delete(entity);
        return ResponseEntity.noContent().build();
    }

    private boolean isValid(DeliveryRequest request) {
        return request != null && request.customerId() > 0 && request.weight() != null
                && request.weight().signum() > 0 && request.pickupAddress() != null
                && !request.pickupAddress().isBlank() && request.deliveryAddress() != null
                && !request.deliveryAddress().isBlank();
    }

    private Delivery toDelivery(DeliveryEntity entity) {
        List<StatusEvent> history = deliveries.findStatusEvents(entity.getId()).stream()
                .map(event -> new StatusEvent(event.getStatus(), event.getNote(), event.getCreatedAt())).toList();
        return new Delivery(entity.getId(), entity.getTrackingCode(), entity.getCustomerId(),
                entity.getPickupAddress(), entity.getDeliveryAddress(), entity.getWeight(),
                entity.getFee(), entity.getStatus(), entity.getCreatedAt(), history);
    }

    public record Delivery(long id, String trackingCode, long customerId, String pickupAddress,
            String deliveryAddress, BigDecimal weight, BigDecimal fee, String status,
            java.time.Instant createdAt, List<StatusEvent> history) {}
    public record DeliveryRequest(long customerId, String pickupAddress, String deliveryAddress, BigDecimal weight) {}
    public record StatusRequest(String status, String note) {}
    public record StatusEvent(String status, String note, java.time.Instant createdAt) {}
}
