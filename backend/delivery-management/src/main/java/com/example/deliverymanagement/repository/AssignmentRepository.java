package com.example.deliverymanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliverymanagement.entity.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    boolean existsByDeliveryIdAndStatus(Long deliveryId, String status);
}
