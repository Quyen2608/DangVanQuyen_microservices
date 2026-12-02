package com.example.deliverymanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliverymanagement.config.ResourceNotFoundException;
import com.example.deliverymanagement.dto.DriverRequest;
import com.example.deliverymanagement.dto.DriverResponse;
import com.example.deliverymanagement.entity.Driver;
import com.example.deliverymanagement.repository.DriverRepository;

@Service
@Transactional
public class DriverService {
    private final DriverRepository drivers;

    public DriverService(DriverRepository drivers) {
        this.drivers = drivers;
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> findAll() {
        return drivers.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DriverResponse findById(Long id) {
        return toResponse(getDriver(id));
    }

    public DriverResponse create(DriverRequest request) {
        checkUniqueFields(request, null);
        Driver driver = new Driver();
        copyRequest(request, driver);
        return toResponse(drivers.save(driver));
    }

    public DriverResponse update(Long id, DriverRequest request) {
        Driver driver = getDriver(id);
        checkUniqueFields(request, driver);
        copyRequest(request, driver);
        return toResponse(drivers.save(driver));
    }

    public void delete(Long id) {
        drivers.delete(getDriver(id));
    }

    private void checkUniqueFields(DriverRequest request, Driver current) {
        if (drivers.existsByLicenseNumberIgnoreCase(request.licenseNumber().trim())
                && (current == null || !current.getLicenseNumber().equalsIgnoreCase(request.licenseNumber().trim()))) {
            throw new IllegalArgumentException("Số giấy phép lái xe đã tồn tại.");
        }
        if (drivers.existsByVehiclePlateIgnoreCase(request.vehiclePlate().trim())
                && (current == null || !current.getVehiclePlate().equalsIgnoreCase(request.vehiclePlate().trim()))) {
            throw new IllegalArgumentException("Biển số xe đã tồn tại.");
        }
    }

    private Driver getDriver(Long id) {
        return drivers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế có mã " + id + "."));
    }

    private void copyRequest(DriverRequest request, Driver driver) {
        driver.setFullName(request.fullName().trim());
        driver.setPhone(request.phone().trim());
        driver.setLicenseNumber(request.licenseNumber().trim());
        driver.setVehicleType(request.vehicleType().trim());
        driver.setVehiclePlate(request.vehiclePlate().trim());
        if (request.available() != null) {
            driver.setAvailable(request.available());
        }
        if (request.active() != null) {
            driver.setActive(request.active());
        }
    }

    private DriverResponse toResponse(Driver driver) {
        return new DriverResponse(driver.getId(), driver.getFullName(), driver.getPhone(),
                driver.getLicenseNumber(), driver.getVehicleType(), driver.getVehiclePlate(),
                driver.isAvailable(), driver.isActive());
    }
}
