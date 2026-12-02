package com.example.deliveryservice.controller;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.entity.DeliveryRatingEntity;
import com.example.deliveryservice.service.DeliveryService;

@RestController
@RequestMapping("/api/deliveries/{deliveryId}/ratings")
@CrossOrigin(origins = "*")
@Transactional
public class DeliveryRatingController {
    private final DeliveryService deliveries;

    public DeliveryRatingController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping
    public ResponseEntity<Rating> getRating(@PathVariable long deliveryId) {
        return deliveries.findRating(deliveryId).map(this::toRating).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createRating(@PathVariable long deliveryId, @RequestBody RatingRequest request) {
        DeliveryEntity delivery = deliveries.findById(deliveryId).orElse(null);
        if (delivery == null) return ResponseEntity.notFound().build();
        if (request == null || request.customerId() != delivery.getCustomerId()
                || request.score() < 1 || request.score() > 5
                || request.comment() != null && request.comment().length() > 1000) {
            return ResponseEntity.badRequest().build();
        }
        if (!"DELIVERED".equals(delivery.getStatus())) {
            return ResponseEntity.unprocessableEntity().body("Chỉ đánh giá được đơn đã giao.");
        }
        if (deliveries.findRating(deliveryId).isPresent()) {
            return ResponseEntity.status(409).body("Đơn hàng này đã được đánh giá.");
        }
        DeliveryRatingEntity saved = deliveries.createRating(deliveryId, request.customerId(),
                request.driverId(), request.score(), request.comment() == null ? "" : request.comment().trim());
        return ResponseEntity.status(201).body(toRating(saved));
    }

    private Rating toRating(DeliveryRatingEntity value) {
        return new Rating(value.getId(), value.getDeliveryId(), value.getCustomerId(), value.getDriverId(),
                value.getScore(), value.getComment(), value.getCreatedAt());
    }
    public record Rating(long id, long deliveryId, long customerId, Long driverId, int score,
            String comment, Instant createdAt) {}
    public record RatingRequest(long customerId, int score, String comment, Long driverId) {}
}
