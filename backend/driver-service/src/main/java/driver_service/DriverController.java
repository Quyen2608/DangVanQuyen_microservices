package driver_service;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin(origins = "*")
public class DriverController {
    private final DriverRepository drivers;

    public DriverController(DriverRepository drivers) {
        this.drivers = drivers;
    }

    @GetMapping
    public List<Driver> getDrivers() {
        return drivers.findAll().stream().sorted(Comparator.comparing(DriverEntity::getId))
                .map(this::toDriver).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Driver> getDriver(@PathVariable long id) {
        return drivers.findById(id).map(this::toDriver).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createDriver(@RequestBody DriverRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        DriverEntity driver = new DriverEntity(request.name().trim(), request.phone().trim(),
                request.licenseNumber().trim(), request.vehicleType().trim(), request.vehiclePlate().trim(),
                request.zones(), true, true);
        return ResponseEntity.status(201).body(toDriver(drivers.save(driver)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDriver(@PathVariable long id, @RequestBody DriverRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        DriverEntity driver = drivers.findById(id).orElse(null);
        if (driver == null) return ResponseEntity.notFound().build();
        driver.update(request.name().trim(), request.phone().trim(), request.licenseNumber().trim(),
                request.vehicleType().trim(), request.vehiclePlate().trim(), request.zones(),
                request.active() == null || request.active());
        return ResponseEntity.ok(toDriver(drivers.save(driver)));
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<Driver> updateAvailability(@PathVariable long id,
            @RequestBody AvailabilityRequest request) {
        DriverEntity driver = drivers.findById(id).orElse(null);
        if (driver == null) return ResponseEntity.notFound().build();
        if (request == null || request.available() == null) return ResponseEntity.badRequest().build();
        if (!driver.isActive() && request.available()) {
            return ResponseEntity.unprocessableEntity().build();
        }
        driver.setAvailable(request.available());
        return ResponseEntity.ok(toDriver(drivers.save(driver)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable long id) {
        if (!drivers.existsById(id)) return ResponseEntity.notFound().build();
        drivers.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isValid(DriverRequest request) {
        return request != null && hasText(request.name()) && hasText(request.phone())
                && hasText(request.licenseNumber()) && hasText(request.vehicleType()) && hasText(request.vehiclePlate());
    }
    private boolean hasText(String value) { return value != null && !value.isBlank(); }
    private Driver toDriver(DriverEntity d) {
        return new Driver(d.getId(), d.getName(), d.getPhone(), d.getLicenseNumber(),
                d.getVehicleType(), d.getVehiclePlate(), d.getZones(), d.isAvailable(), d.isActive());
    }

    public record Driver(long id, String name, String phone, String licenseNumber, String vehicleType,
            String vehiclePlate, List<String> zones, boolean available, boolean active) {}
    public record DriverRequest(String name, String phone, String licenseNumber, String vehicleType,
            String vehiclePlate, List<String> zones, Boolean active) {}
    public record AvailabilityRequest(Boolean available) {}
}
