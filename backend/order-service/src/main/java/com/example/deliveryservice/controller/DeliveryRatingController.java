package com.example.deliveryservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.deliveryservice.dto.RatingRequest;
import com.example.deliveryservice.dto.RatingResponse;
import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.entity.DeliveryRatingEntity;
import com.example.deliveryservice.exception.BusinessRuleException;
import com.example.deliveryservice.exception.ConflictException;
import com.example.deliveryservice.exception.ResourceNotFoundException;
import com.example.deliveryservice.service.DeliveryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/deliveries/{deliveryId}/ratings")
public class DeliveryRatingController {
    private final DeliveryService deliveries;

    public DeliveryRatingController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping
    public RatingResponse getRating(@PathVariable long deliveryId) {
        return deliveries.findRating(deliveryId).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Chưa có đánh giá cho đơn giao hàng này."));
    }

    @PostMapping
    public ResponseEntity<RatingResponse> createRating(
            @PathVariable long deliveryId, @Valid @RequestBody RatingRequest request) {
        DeliveryEntity delivery = deliveries.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng: " + deliveryId));
        if (request.customerId() != delivery.getCustomerId()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Khách hàng không sở hữu đơn giao hàng này.");
        }
        if (!"DELIVERED".equals(delivery.getStatus())) {
            throw new BusinessRuleException("Chỉ đánh giá được đơn đã giao.");
        }
        if (deliveries.findRating(deliveryId).isPresent()) {
            throw new ConflictException("Đơn hàng này đã được đánh giá.");
        }
        DeliveryRatingEntity saved = deliveries.createRating(deliveryId, request.customerId(),
                request.driverId(), request.score(), request.comment() == null ? "" : request.comment().trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    private RatingResponse toResponse(DeliveryRatingEntity value) {
        return new RatingResponse(value.getId(), value.getDeliveryId(), value.getCustomerId(), value.getDriverId(),
                value.getScore(), value.getComment(), value.getCreatedAt());
    }
}
