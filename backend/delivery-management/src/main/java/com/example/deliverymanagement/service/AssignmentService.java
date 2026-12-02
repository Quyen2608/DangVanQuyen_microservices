package com.example.deliverymanagement.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliverymanagement.config.ResourceNotFoundException;
import com.example.deliverymanagement.dto.AssignmentRequest;
import com.example.deliverymanagement.dto.AssignmentResponse;
import com.example.deliverymanagement.entity.Assignment;
import com.example.deliverymanagement.entity.Delivery;
import com.example.deliverymanagement.entity.Driver;
import com.example.deliverymanagement.entity.Employee;
import com.example.deliverymanagement.repository.AssignmentRepository;
import com.example.deliverymanagement.repository.DeliveryRepository;
import com.example.deliverymanagement.repository.DriverRepository;
import com.example.deliverymanagement.repository.EmployeeRepository;

@Service
@Transactional
public class AssignmentService {
    private final AssignmentRepository assignments;
    private final DeliveryRepository deliveries;
    private final DriverRepository drivers;
    private final EmployeeRepository employees;

    public AssignmentService(AssignmentRepository assignments, DeliveryRepository deliveries,
            DriverRepository drivers, EmployeeRepository employees) {
        this.assignments = assignments;
        this.deliveries = deliveries;
        this.drivers = drivers;
        this.employees = employees;
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> findAll() {
        return assignments.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AssignmentResponse findById(Long id) {
        return toResponse(getAssignment(id));
    }

    public AssignmentResponse create(AssignmentRequest request) {
        Delivery delivery = getDelivery(request.deliveryId());
        Driver driver = getDriver(request.driverId());
        Employee employee = getEmployee(request.employeeId());
        if (assignments.existsByDeliveryIdAndStatus(request.deliveryId(), "ASSIGNED")) {
            throw new IllegalArgumentException("Đơn hàng đã được phân công cho tài xế.");
        }
        if (!driver.isActive() || !driver.isAvailable()) {
            throw new IllegalArgumentException("Tài xế chưa sẵn sàng để nhận đơn.");
        }
        if (List.of("DELIVERED", "CANCELLED").contains(delivery.getStatus())) {
            throw new IllegalArgumentException("Không thể phân công đơn đã hoàn tất hoặc đã hủy.");
        }

        Assignment assignment = new Assignment();
        assignment.setDelivery(delivery);
        assignment.setDriver(driver);
        assignment.setAssignedBy(employee);
        assignment.setStatus("ASSIGNED");
        driver.setAvailable(false);
        delivery.setStatus("ASSIGNED");
        return toResponse(assignments.save(assignment));
    }

    public AssignmentResponse update(Long id, AssignmentRequest request) {
        Assignment assignment = getAssignment(id);
        Driver oldDriver = assignment.getDriver();
        Delivery delivery = getDelivery(request.deliveryId());
        Driver newDriver = getDriver(request.driverId());
        Employee employee = getEmployee(request.employeeId());
        String status = normalizeStatus(request.status());

        boolean driverChanged = !oldDriver.getId().equals(newDriver.getId());
        boolean assignmentOpen = "ASSIGNED".equals(status);
        boolean mustClaimDriver = driverChanged || !"ASSIGNED".equals(assignment.getStatus());
        if (assignmentOpen && (!newDriver.isActive() || (mustClaimDriver && !newDriver.isAvailable()))) {
            throw new IllegalArgumentException("Tài xế chưa sẵn sàng để nhận đơn.");
        }
        if (driverChanged) {
            oldDriver.setAvailable(true);
        }
        if (assignmentOpen && mustClaimDriver) {
            newDriver.setAvailable(false);
        } else if (!assignmentOpen) {
            newDriver.setAvailable(true);
        }

        assignment.setDelivery(delivery);
        assignment.setDriver(newDriver);
        assignment.setAssignedBy(employee);
        assignment.setStatus(status);
        if ("DELIVERED".equals(status)) {
            delivery.setStatus("DELIVERED");
        } else if ("FAILED".equals(status)) {
            delivery.setStatus("FAILED");
        } else if ("CANCELLED".equals(status)) {
            delivery.setStatus("CANCELLED");
        } else {
            delivery.setStatus("ASSIGNED");
        }
        return toResponse(assignments.save(assignment));
    }

    public void delete(Long id) {
        Assignment assignment = getAssignment(id);
        if ("ASSIGNED".equals(assignment.getStatus())) {
            assignment.getDriver().setAvailable(true);
            assignment.getDelivery().setStatus("PENDING");
        }
        assignments.delete(assignment);
    }

    private String normalizeStatus(String status) {
        String normalized = status == null || status.isBlank()
                ? "ASSIGNED" : status.trim().toUpperCase(Locale.ROOT);
        if (!List.of("ASSIGNED", "DELIVERED", "FAILED", "CANCELLED").contains(normalized)) {
            throw new IllegalArgumentException("Trạng thái phân công không hợp lệ.");
        }
        return normalized;
    }

    private Assignment getAssignment(Long id) {
        return assignments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phân công có mã " + id + "."));
    }

    private Delivery getDelivery(Long id) {
        return deliveries.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng có mã " + id + "."));
    }

    private Driver getDriver(Long id) {
        return drivers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế có mã " + id + "."));
    }

    private Employee getEmployee(Long id) {
        if (id == null) {
            return null;
        }
        return employees.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên có mã " + id + "."));
    }

    private AssignmentResponse toResponse(Assignment assignment) {
        return new AssignmentResponse(assignment.getId(), assignment.getDelivery().getId(),
                assignment.getDelivery().getTrackingCode(), assignment.getDriver().getId(),
                assignment.getDriver().getFullName(),
                assignment.getAssignedBy() == null ? null : assignment.getAssignedBy().getId(),
                assignment.getAssignedBy() == null ? null : assignment.getAssignedBy().getFullName(),
                assignment.getStatus(), assignment.getAssignedAt());
    }
}
