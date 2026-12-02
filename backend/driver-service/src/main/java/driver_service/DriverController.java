package driver_service;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import driver_service.dto.AvailabilityRequest;
import driver_service.dto.DriverRequest;
import driver_service.dto.DriverResponse;
import driver_service.exception.ConflictException;
import driver_service.exception.ResourceNotFoundException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {
    private final DriverRepository drivers;

    public DriverController(DriverRepository drivers) {
        this.drivers = drivers;
    }

    @GetMapping
    public List<DriverResponse> getDrivers() {
        return drivers.findAll().stream().sorted(Comparator.comparing(DriverEntity::getId))
                .map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public DriverResponse getDriver(@PathVariable long id) {
        return drivers.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế: " + id));
    }

    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(@Valid @RequestBody DriverRequest request) {
        ensureUniqueFields(request, null);
        DriverEntity driver = new DriverEntity(request.name().trim(), request.phone().trim(),
                request.licenseNumber().trim(), request.vehicleType().trim(), request.vehiclePlate().trim(),
                request.zones().stream().map(String::trim).toList(), true, true);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(drivers.save(driver)));
    }

    @PutMapping("/{id}")
    public DriverResponse updateDriver(@PathVariable long id, @Valid @RequestBody DriverRequest request) {
        DriverEntity driver = drivers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế: " + id));
        ensureUniqueFields(request, id);
        driver.update(request.name().trim(), request.phone().trim(), request.licenseNumber().trim(),
                request.vehicleType().trim(), request.vehiclePlate().trim(),
                request.zones().stream().map(String::trim).toList(), request.active() == null || request.active());
        return toResponse(drivers.save(driver));
    }

    @PatchMapping("/{id}/availability")
    public DriverResponse updateAvailability(
            @PathVariable long id, @Valid @RequestBody AvailabilityRequest request) {
        DriverEntity driver = drivers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế: " + id));
        if (!driver.isActive() && request.available()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY, "Tài xế không hoạt động không thể nhận đơn.");
        }
        driver.setAvailable(request.available());
        return toResponse(drivers.save(driver));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable long id) {
        if (!drivers.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy tài xế: " + id);
        }
        drivers.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void ensureUniqueFields(DriverRequest request, Long currentId) {
        if (drivers.existsByLicenseNumberIgnoreCase(request.licenseNumber().trim())
                && !isCurrentLicense(request.licenseNumber(), currentId)) {
            throw new ConflictException("Số giấy phép lái xe đã tồn tại.");
        }
        if (drivers.existsByVehiclePlateIgnoreCase(request.vehiclePlate().trim())
                && !isCurrentPlate(request.vehiclePlate(), currentId)) {
            throw new ConflictException("Biển số xe đã tồn tại.");
        }
    }

    private boolean isCurrentLicense(String licenseNumber, Long currentId) {
        return currentId != null && drivers.findById(currentId)
                .map(driver -> driver.getLicenseNumber().equalsIgnoreCase(licenseNumber.trim())).orElse(false);
    }

    private boolean isCurrentPlate(String vehiclePlate, Long currentId) {
        return currentId != null && drivers.findById(currentId)
                .map(driver -> driver.getVehiclePlate().equalsIgnoreCase(vehiclePlate.trim())).orElse(false);
    }

    private DriverResponse toResponse(DriverEntity driver) {
        return new DriverResponse(driver.getId(), driver.getName(), driver.getPhone(), driver.getLicenseNumber(),
                driver.getVehicleType(), driver.getVehiclePlate(), List.copyOf(driver.getZones()),
                driver.isAvailable(), driver.isActive());
    }
}
