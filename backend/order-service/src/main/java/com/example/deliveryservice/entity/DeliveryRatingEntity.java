package com.example.deliveryservice.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "lab2_delivery_ratings")
public class DeliveryRatingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private long deliveryId;
    @Column(nullable = false)
    private long customerId;
    private Long driverId;
    @Column(nullable = false)
    private int score;
    @Column(length = 1000)
    private String comment;
    @Column(nullable = false)
    private Instant createdAt;

    protected DeliveryRatingEntity() {
    }

    public DeliveryRatingEntity(long deliveryId, long customerId, Long driverId, int score,
            String comment, Instant createdAt) {
        this.deliveryId = deliveryId;
        this.customerId = customerId;
        this.driverId = driverId;
        this.score = score;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public long getDeliveryId() { return deliveryId; }
    public long getCustomerId() { return customerId; }
    public Long getDriverId() { return driverId; }
    public int getScore() { return score; }
    public String getComment() { return comment; }
    public Instant getCreatedAt() { return createdAt; }
}
