package com.example.deliveryservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliveryservice.entity.DeliveryStatusEventEntity;

public interface DeliveryStatusEventRepository extends JpaRepository<DeliveryStatusEventEntity, Long> {
    List<DeliveryStatusEventEntity> findByDeliveryIdOrderByCreatedAt(Long deliveryId);
    void deleteByDeliveryId(Long deliveryId);
}
