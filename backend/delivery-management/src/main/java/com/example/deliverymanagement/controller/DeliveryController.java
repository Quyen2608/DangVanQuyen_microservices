package com.example.deliverymanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.deliverymanagement.dto.DeliveryRequest;
import com.example.deliverymanagement.dto.DeliveryResponse;
import com.example.deliverymanagement.dto.StatusRequest;
import com.example.deliverymanagement.service.DeliveryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {
    private final DeliveryService deliveries;

    public DeliveryController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping
    public List<DeliveryResponse> findAll() {
        return deliveries.findAll();
    }

    @GetMapping("/{id}")
    public DeliveryResponse findById(@PathVariable Long id) {
        return deliveries.findById(id);
    }

    @GetMapping("/tracking/{trackingCode}")
    public DeliveryResponse findByTrackingCode(@PathVariable String trackingCode) {
        return deliveries.findByTrackingCode(trackingCode);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryResponse create(@Valid @RequestBody DeliveryRequest request) {
        return deliveries.create(request);
    }

    @PutMapping("/{id}")
    public DeliveryResponse update(@PathVariable Long id, @Valid @RequestBody DeliveryRequest request) {
        return deliveries.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public DeliveryResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return deliveries.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        deliveries.delete(id);
    }
}
