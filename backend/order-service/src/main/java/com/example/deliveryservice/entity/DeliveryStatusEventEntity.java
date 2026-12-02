package com.example.deliveryservice.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "lab2_delivery_status_events")
public class DeliveryStatusEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    private DeliveryEntity delivery;
    @Column(nullable = false, length = 30)
    private String status;
    @Column(length = 500)
    private String note;
    @Column(nullable = false)
    private Instant createdAt;

    protected DeliveryStatusEventEntity() {
    }

    public DeliveryStatusEventEntity(DeliveryEntity delivery, String status, String note) {
        this.delivery = delivery;
        this.status = status;
        this.note = note;
    }

    @PrePersist
    void setCreatedAt() { if (createdAt == null) createdAt = Instant.now(); }
    public Long getId() { return id; }
    public String getStatus() { return status; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
