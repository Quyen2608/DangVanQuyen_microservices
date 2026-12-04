package com.example.deliveryservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;

import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.entity.DeliveryRatingEntity;
import com.example.deliveryservice.entity.DeliveryStatusEventEntity;
import com.example.deliveryservice.client.CustomerClient;
import com.example.deliveryservice.repository.DeliveryRatingRepository;
import com.example.deliveryservice.repository.DeliveryRepository;
import com.example.deliveryservice.repository.DeliveryStatusEventRepository;

@Service
@Transactional
public class DeliveryService {
    private static final BigDecimal BASE_FEE = new BigDecimal("15000");
    private static final BigDecimal PER_KG = new BigDecimal("5000");

    private final DeliveryRepository deliveries;
    private final DeliveryStatusEventRepository events;
    private final DeliveryRatingRepository ratings;
    private final CustomerClient customers;
    private final ApplicationEventPublisher applicationEvents;

    public DeliveryService(DeliveryRepository deliveries, DeliveryStatusEventRepository events,
            DeliveryRatingRepository ratings, CustomerClient customers, ApplicationEventPublisher applicationEvents) {
        this.deliveries = deliveries;
        this.events = events;
        this.ratings = ratings;
        this.customers = customers;
        this.applicationEvents = applicationEvents;
    }

    @Transactional(readOnly = true)
    public List<DeliveryEntity> findAll() {
        return deliveries.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryEntity> findById(long id) {
        return deliveries.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryEntity> findByTrackingCode(String trackingCode) {
        return deliveries.findByTrackingCodeIgnoreCase(trackingCode);
    }

    public DeliveryEntity create(long customerId, String pickupAddress, String deliveryAddress, BigDecimal weight) {
        customers.getById(customerId);
        BigDecimal normalizedWeight = weight.setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = calculateFee(normalizedWeight);
        String trackingCode = "DLV" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
        DeliveryEntity saved = deliveries.save(new DeliveryEntity(trackingCode, customerId,
                pickupAddress, deliveryAddress, normalizedWeight, fee));
        events.save(new DeliveryStatusEventEntity(saved, "PENDING", "Đơn hàng được tạo."));
        applicationEvents.publishEvent(new DeliveryCreatedEvent(saved.getId(), saved.getTrackingCode(), Instant.now()));
        return saved;
    }

    public DeliveryEntity update(DeliveryEntity delivery, long customerId, String pickupAddress,
            String deliveryAddress, BigDecimal weight) {
        customers.getById(customerId);
        BigDecimal normalizedWeight = weight.setScale(2, RoundingMode.HALF_UP);
        delivery.update(customerId, pickupAddress, deliveryAddress, normalizedWeight, calculateFee(normalizedWeight));
        return deliveries.save(delivery);
    }

    public DeliveryEntity updateStatus(DeliveryEntity delivery, String status, String note) {
        delivery.setStatus(status);
        DeliveryEntity saved = deliveries.save(delivery);
        events.save(new DeliveryStatusEventEntity(saved, status, note));
        return saved;
    }

    public void delete(DeliveryEntity delivery) {
        ratings.deleteByDeliveryId(delivery.getId());
        events.deleteByDeliveryId(delivery.getId());
        deliveries.delete(delivery);
    }

    @Transactional(readOnly = true)
    public List<DeliveryStatusEventEntity> findStatusEvents(long deliveryId) {
        return events.findByDeliveryIdOrderByCreatedAt(deliveryId);
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryRatingEntity> findRating(long deliveryId) {
        return ratings.findByDeliveryId(deliveryId);
    }

    public DeliveryRatingEntity createRating(long deliveryId, long customerId, Long driverId,
            int score, String comment) {
        return ratings.save(new DeliveryRatingEntity(deliveryId, customerId, driverId,
                score, comment, Instant.now()));
    }

    private BigDecimal calculateFee(BigDecimal weight) {
        return BASE_FEE.add(weight.setScale(0, RoundingMode.CEILING).multiply(PER_KG));
    }
}
