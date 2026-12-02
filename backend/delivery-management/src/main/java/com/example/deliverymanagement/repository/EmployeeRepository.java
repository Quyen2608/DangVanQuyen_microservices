package com.example.deliverymanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliverymanagement.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
