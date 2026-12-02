package com.example.deliverymanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliverymanagement.entity.Driver;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);
    boolean existsByVehiclePlateIgnoreCase(String vehiclePlate);
}
