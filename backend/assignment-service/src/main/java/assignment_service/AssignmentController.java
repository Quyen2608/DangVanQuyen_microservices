package assignment_service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/assignments")
@CrossOrigin(origins = "*")
@Transactional
public class AssignmentController {
    private final AssignmentRepository assignments;
    private final RestClient deliveryClient;
    private final RestClient driverClient;

    public AssignmentController(AssignmentRepository assignments, RestClient.Builder builder,
            @Value("${services.delivery-url}") String deliveryUrl,
            @Value("${services.driver-url}") String driverUrl) {
        this.assignments = assignments;
        this.deliveryClient = builder.baseUrl(deliveryUrl).build();
        this.driverClient = builder.baseUrl(driverUrl).build();
    }

    @GetMapping
    public List<Assignment> getAssignments(@RequestParam(required = false) Long deliveryId) {
        return assignments.findAll().stream()
                .filter(item -> deliveryId == null || item.getDeliveryId() == deliveryId)
                .map(this::toAssignment).toList();
    }

    @GetMapping("/statistics/drivers")
    public List<DriverStatistics> getDriverStatistics() {
        return assignments.findAll().stream()
                .collect(Collectors.groupingBy(AssignmentEntity::getDriverId))
                .entrySet().stream().map(entry -> {
                    long delivered = entry.getValue().stream().filter(a -> "DELIVERED".equals(a.getStatus())).count();
                    long failed = entry.getValue().stream().filter(a -> "FAILED".equals(a.getStatus())).count();
                    long total = entry.getValue().size();
                    return new DriverStatistics(entry.getKey(), total, delivered, failed,
                            total == 0 ? 0 : delivered * 100.0 / total);
                }).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Assignment> getAssignment(@PathVariable long id) {
        return assignments.findById(id).map(this::toAssignment).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createAssignment(@RequestBody AssignmentRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        if (assignments.existsByDeliveryIdAndStatus(request.deliveryId(), "ASSIGNED")) {
            return ResponseEntity.status(409).body("Đơn hàng đã được phân công.");
        }
        try {
            Map<?, ?> delivery = deliveryClient.get().uri("/api/deliveries/{id}", request.deliveryId())
                    .retrieve().body(Map.class);
            Map<?, ?> driver = driverClient.get().uri("/api/drivers/{id}", request.driverId())
                    .retrieve().body(Map.class);
            if (delivery == null || driver == null || Boolean.FALSE.equals(driver.get("active"))
                    || Boolean.FALSE.equals(driver.get("available"))
                    || List.of("DELIVERED", "CANCELLED").contains(delivery.get("status"))) {
                return ResponseEntity.unprocessableEntity().build();
            }
        } catch (HttpClientErrorException.NotFound exception) {
            return ResponseEntity.badRequest().build();
        }
        driverClient.patch().uri("/api/drivers/{id}/availability", request.driverId())
                .body(Map.of("available", false)).retrieve().toBodilessEntity();
        AssignmentEntity entity = assignments.save(
                new AssignmentEntity(request.deliveryId(), request.driverId(), "ASSIGNED", Instant.now()));
        return ResponseEntity.status(201).body(toAssignment(entity));
    }

    @PutMapping("/{id}/driver")
    public ResponseEntity<?> changeDriver(@PathVariable long id, @RequestBody DriverChangeRequest request) {
        AssignmentEntity entity = assignments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!"ASSIGNED".equals(entity.getStatus())) return ResponseEntity.unprocessableEntity().build();
        if (request == null || request.driverId() < 1) return ResponseEntity.badRequest().build();
        if (request.driverId() == entity.getDriverId()) return ResponseEntity.ok(toAssignment(entity));
        try {
            Map<?, ?> driver = driverClient.get().uri("/api/drivers/{id}", request.driverId())
                    .retrieve().body(Map.class);
            if (driver == null || Boolean.FALSE.equals(driver.get("active"))
                    || Boolean.FALSE.equals(driver.get("available"))) {
                return ResponseEntity.unprocessableEntity().build();
            }
        } catch (HttpClientErrorException.NotFound exception) {
            return ResponseEntity.badRequest().build();
        }
        driverClient.patch().uri("/api/drivers/{id}/availability", request.driverId())
                .body(Map.of("available", false)).retrieve().toBodilessEntity();
        driverClient.patch().uri("/api/drivers/{id}/availability", entity.getDriverId())
                .body(Map.of("available", true)).retrieve().toBodilessEntity();
        entity.changeDriver(request.driverId());
        return ResponseEntity.ok(toAssignment(assignments.save(entity)));
    }

    @PatchMapping("/{id}/result")
    public ResponseEntity<?> recordResult(@PathVariable long id, @RequestBody ResultRequest request) {
        AssignmentEntity entity = assignments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!"ASSIGNED".equals(entity.getStatus())) return ResponseEntity.unprocessableEntity().build();
        String result = request == null || request.status() == null
                ? "" : request.status().trim().toUpperCase(Locale.ROOT);
        if (!List.of("DELIVERED", "FAILED").contains(result)) return ResponseEntity.badRequest().build();
        deliveryClient.patch().uri("/api/deliveries/{id}/status", entity.getDeliveryId())
                .body(Map.of("status", result, "note", "Kết quả giao hàng được cập nhật."))
                .retrieve().toBodilessEntity();
        driverClient.patch().uri("/api/drivers/{id}/availability", entity.getDriverId())
                .body(Map.of("available", true)).retrieve().toBodilessEntity();
        entity.recordResult(result);
        return ResponseEntity.ok(toAssignment(assignments.save(entity)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAssignment(@PathVariable long id, @RequestBody AssignmentRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        AssignmentEntity entity = assignments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (!"ASSIGNED".equals(entity.getStatus())) return ResponseEntity.unprocessableEntity().build();
        return changeDriver(id, new DriverChangeRequest(request.driverId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssignment(@PathVariable long id) {
        AssignmentEntity entity = assignments.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if ("ASSIGNED".equals(entity.getStatus())) {
            driverClient.patch().uri("/api/drivers/{id}/availability", entity.getDriverId())
                    .body(Map.of("available", true)).retrieve().toBodilessEntity();
        }
        assignments.delete(entity);
        return ResponseEntity.noContent().build();
    }

    private boolean isValid(AssignmentRequest request) {
        return request != null && request.deliveryId() > 0 && request.driverId() > 0;
    }
    private Assignment toAssignment(AssignmentEntity entity) {
        return new Assignment(entity.getId(), entity.getDeliveryId(), entity.getDriverId(),
                entity.getStatus(), entity.getAssignedAt());
    }
    public record Assignment(long id, long deliveryId, long driverId, String status, Instant assignedAt) {}
    public record AssignmentRequest(long deliveryId, long driverId) {}
    public record DriverChangeRequest(long driverId) {}
    public record ResultRequest(String status) {}
    public record DriverStatistics(long driverId, long totalAssignments, long delivered, long failed, double successRate) {}
}
