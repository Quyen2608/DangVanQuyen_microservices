package com.example.deliveryservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliveryservice.entity.DeliveryRatingEntity;

public interface DeliveryRatingRepository extends JpaRepository<DeliveryRatingEntity, Long> {
    Optional<DeliveryRatingEntity> findByDeliveryId(long deliveryId);
    void deleteByDeliveryId(long deliveryId);
}
