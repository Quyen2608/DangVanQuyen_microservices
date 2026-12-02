package com.example.deliveryservice.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "lab2_deliveries")
public class DeliveryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String trackingCode;
    @Column(nullable = false)
    private long customerId;
    @Column(nullable = false, length = 500)
    private String pickupAddress;
    @Column(nullable = false, length = 500)
    private String deliveryAddress;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal weight;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fee;
    @Column(nullable = false, length = 30)
    private String status = "PENDING";
    @Column(nullable = false)
    private Instant createdAt;

    protected DeliveryEntity() {
    }

    public DeliveryEntity(String trackingCode, long customerId, String pickupAddress,
            String deliveryAddress, BigDecimal weight, BigDecimal fee) {
        this.trackingCode = trackingCode;
        this.customerId = customerId;
        this.pickupAddress = pickupAddress;
        this.deliveryAddress = deliveryAddress;
        this.weight = weight;
        this.fee = fee;
    }

    @PrePersist
    void setCreatedAt() { if (createdAt == null) createdAt = Instant.now(); }

    public Long getId() { return id; }
    public String getTrackingCode() { return trackingCode; }
    public long getCustomerId() { return customerId; }
    public String getPickupAddress() { return pickupAddress; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public BigDecimal getWeight() { return weight; }
    public BigDecimal getFee() { return fee; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void update(long customerId, String pickupAddress, String deliveryAddress, BigDecimal weight, BigDecimal fee) {
        this.customerId = customerId;
        this.pickupAddress = pickupAddress;
        this.deliveryAddress = deliveryAddress;
        this.weight = weight;
        this.fee = fee;
    }
    public void setStatus(String status) { this.status = status; }
}
