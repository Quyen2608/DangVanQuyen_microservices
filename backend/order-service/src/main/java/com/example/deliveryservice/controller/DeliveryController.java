package com.example.deliveryservice.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.deliveryservice.dto.DeliveryRequest;
import com.example.deliveryservice.dto.DeliveryResponse;
import com.example.deliveryservice.dto.DeliveryStatusRequest;
import com.example.deliveryservice.dto.StatusEventResponse;
import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.exception.BusinessRuleException;
import com.example.deliveryservice.exception.ResourceNotFoundException;
import com.example.deliveryservice.service.DeliveryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {
    private static final List<String> STATUSES =
            List.of("PENDING", "ASSIGNMENT_PENDING", "ASSIGNED", "PICKED_UP", "IN_TRANSIT",
                    "DELIVERED", "CANCELLED", "FAILED");

    private final DeliveryService deliveries;

    public DeliveryController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping
    public List<DeliveryResponse> getDeliveries() {
        return deliveries.findAll().stream()
                .sorted(Comparator.comparing(DeliveryEntity::getId))
                .map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public DeliveryResponse getDelivery(@PathVariable long id) {
        return deliveries.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng: " + id));
    }

    @GetMapping("/tracking/{trackingCode}")
    public DeliveryResponse track(@PathVariable String trackingCode) {
        return deliveries.findByTrackingCode(trackingCode).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã vận đơn: " + trackingCode));
    }

    @PostMapping
    public ResponseEntity<DeliveryResponse> createDelivery(@Valid @RequestBody DeliveryRequest request) {
        DeliveryEntity saved = deliveries.create(request.customerId(), request.pickupAddress().trim(),
                request.deliveryAddress().trim(), request.weight());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public DeliveryResponse updateDelivery(@PathVariable long id, @Valid @RequestBody DeliveryRequest request) {
        DeliveryEntity entity = deliveries.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng: " + id));
        if (!"PENDING".equals(entity.getStatus())) {
            throw new BusinessRuleException("Chỉ sửa được đơn đang chờ xử lý.");
        }
        entity = deliveries.update(entity, request.customerId(), request.pickupAddress().trim(),
                request.deliveryAddress().trim(), request.weight());
        return toResponse(entity);
    }

    @PatchMapping("/{id}/status")
    public DeliveryResponse updateStatus(
            @PathVariable long id, @Valid @RequestBody DeliveryStatusRequest request) {
        DeliveryEntity entity = deliveries.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng: " + id));
        String status = request.status().trim().toUpperCase(Locale.ROOT);
        if (!STATUSES.contains(status)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Trạng thái không hợp lệ.");
        }
        if (List.of("DELIVERED", "CANCELLED").contains(entity.getStatus())) {
            throw new BusinessRuleException("Đơn đã kết thúc, không thể đổi trạng thái.");
        }
        return toResponse(deliveries.updateStatus(entity, status,
                request.note() == null ? "" : request.note().trim()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDelivery(@PathVariable long id) {
        DeliveryEntity entity = deliveries.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng: " + id));
        if (!"PENDING".equals(entity.getStatus())) {
            throw new BusinessRuleException("Chỉ xóa được đơn đang chờ xử lý.");
        }
        deliveries.delete(entity);
        return ResponseEntity.noContent().build();
    }

    private DeliveryResponse toResponse(DeliveryEntity entity) {
        List<StatusEventResponse> history = deliveries.findStatusEvents(entity.getId()).stream()
                .map(event -> new StatusEventResponse(
                        event.getStatus(), event.getNote(), event.getCreatedAt()))
                .toList();
        return new DeliveryResponse(entity.getId(), entity.getTrackingCode(), entity.getCustomerId(),
                entity.getPickupAddress(), entity.getDeliveryAddress(), entity.getWeight(),
                entity.getFee(), entity.getStatus(), entity.getCreatedAt(), history);
    }
}
