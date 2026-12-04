package assignment_service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import assignment_service.dto.AssignmentRequest;
import assignment_service.dto.AssignmentResponse;
import assignment_service.dto.DriverChangeRequest;
import assignment_service.dto.DriverStatisticsResponse;
import assignment_service.dto.ResultRequest;
import assignment_service.exception.BusinessRuleException;
import assignment_service.exception.ConflictException;
import assignment_service.exception.ResourceNotFoundException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/assignments")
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
    public List<AssignmentResponse> getAssignments(@RequestParam(required = false) Long deliveryId) {
        return assignments.findAll().stream()
                .filter(item -> deliveryId == null || item.getDeliveryId() == deliveryId)
                .map(this::toResponse).toList();
    }

    @GetMapping("/statistics/drivers")
    public List<DriverStatisticsResponse> getDriverStatistics() {
        return assignments.findAll().stream()
                .collect(Collectors.groupingBy(AssignmentEntity::getDriverId))
                .entrySet().stream().map(entry -> {
                    long delivered = entry.getValue().stream().filter(a -> "DELIVERED".equals(a.getStatus())).count();
                    long failed = entry.getValue().stream().filter(a -> "FAILED".equals(a.getStatus())).count();
                    long total = entry.getValue().size();
                    return new DriverStatisticsResponse(entry.getKey(), total, delivered, failed,
                            total == 0 ? 0 : delivered * 100.0 / total);
                }).toList();
    }

    @GetMapping("/{id}")
    public AssignmentResponse getAssignment(@PathVariable long id) {
        return assignments.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phân công: " + id));
    }

    @PostMapping
    public ResponseEntity<AssignmentResponse> createAssignment(@Valid @RequestBody AssignmentRequest request) {
        if (assignments.existsByDeliveryIdAndStatus(request.deliveryId(), "ASSIGNED")) {
            throw new ConflictException("Đơn giao hàng đã được phân công.");
        }
        verifyAssignmentEligibility(request.deliveryId(), request.driverId());
        setDriverAvailability(request.driverId(), false);
        AssignmentEntity entity = assignments.save(
                new AssignmentEntity(request.deliveryId(), request.driverId(), "ASSIGNED", Instant.now()));
        updateDeliveryStatus(request.deliveryId(), "ASSIGNED", "Đơn giao hàng đã được phân công.");
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(entity));
    }

    @PutMapping("/{id}/driver")
    public AssignmentResponse changeDriver(@PathVariable long id, @Valid @RequestBody DriverChangeRequest request) {
        return changeAssignedDriver(id, request.driverId());
    }

    @PatchMapping("/{id}/result")
    public AssignmentResponse recordResult(@PathVariable long id, @Valid @RequestBody ResultRequest request) {
        AssignmentEntity entity = getAssignedEntity(id);
        String result = request.status().trim().toUpperCase();
        deliveryClient.patch().uri("/api/deliveries/{id}/status", entity.getDeliveryId())
                .body(Map.of("status", result, "note", "Kết quả giao hàng được cập nhật."))
                .retrieve().toBodilessEntity();
        setDriverAvailability(entity.getDriverId(), true);
        entity.recordResult(result);
        return toResponse(assignments.save(entity));
    }

    @PutMapping("/{id}")
    public AssignmentResponse updateAssignment(
            @PathVariable long id, @Valid @RequestBody AssignmentRequest request) {
        getAssignedEntity(id);
        return changeAssignedDriver(id, request.driverId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssignment(@PathVariable long id) {
        AssignmentEntity entity = assignments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phân công: " + id));
        if ("ASSIGNED".equals(entity.getStatus())) {
            setDriverAvailability(entity.getDriverId(), true);
        }
        assignments.delete(entity);
        return ResponseEntity.noContent().build();
    }

    private AssignmentResponse changeAssignedDriver(long id, long newDriverId) {
        AssignmentEntity entity = getAssignedEntity(id);
        if (newDriverId == entity.getDriverId()) {
            return toResponse(entity);
        }
        verifyDriverAvailable(newDriverId);
        setDriverAvailability(newDriverId, false);
        setDriverAvailability(entity.getDriverId(), true);
        entity.changeDriver(newDriverId);
        return toResponse(assignments.save(entity));
    }

    private AssignmentEntity getAssignedEntity(long id) {
        AssignmentEntity entity = assignments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phân công: " + id));
        if (!"ASSIGNED".equals(entity.getStatus())) {
            throw new BusinessRuleException("Chỉ có thể thay đổi phân công đang hoạt động.");
        }
        return entity;
    }

    private void verifyAssignmentEligibility(long deliveryId, long driverId) {
        Map<?, ?> delivery = deliveryClient.get()
                .uri("/api/deliveries/{id}", deliveryId)
                .retrieve().body(Map.class);
        if (delivery == null || List.of("DELIVERED", "CANCELLED").contains(delivery.get("status"))) {
            throw new BusinessRuleException("Đơn giao hàng không thể được phân công.");
        }
        verifyDriverAvailable(driverId);
    }

    private void verifyDriverAvailable(long driverId) {
        Map<?, ?> driver = driverClient.get().uri("/api/drivers/{id}", driverId)
                .retrieve().body(Map.class);
        if (driver == null || Boolean.FALSE.equals(driver.get("active"))
                || Boolean.FALSE.equals(driver.get("available"))) {
            throw new BusinessRuleException("Tài xế không hoạt động hoặc không sẵn sàng.");
        }
    }

    private void setDriverAvailability(long driverId, boolean available) {
        driverClient.patch().uri("/api/drivers/{id}/availability", driverId)
                .body(Map.of("available", available)).retrieve().toBodilessEntity();
    }

    private void updateDeliveryStatus(long deliveryId, String status, String note) {
        deliveryClient.patch().uri("/api/deliveries/{id}/status", deliveryId)
                .body(Map.of("status", status, "note", note)).retrieve().toBodilessEntity();
    }

    private AssignmentResponse toResponse(AssignmentEntity entity) {
        return new AssignmentResponse(entity.getId(), entity.getDeliveryId(), entity.getDriverId(),
                entity.getStatus(), entity.getAssignedAt());
    }
}
