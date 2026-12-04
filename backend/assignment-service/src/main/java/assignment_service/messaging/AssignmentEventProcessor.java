package assignment_service.messaging;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import assignment_service.AssignmentEntity;
import assignment_service.AssignmentRepository;
import assignment_service.dto.DeliveryAssignmentRequested;

@Service
public class AssignmentEventProcessor {
    private final AssignmentRepository assignments;
    private final RestClient deliveryClient;
    private final RestClient driverClient;

    public AssignmentEventProcessor(
            AssignmentRepository assignments,
            RestClient.Builder builder,
            @Value("${services.delivery-url}") String deliveryUrl,
            @Value("${services.driver-url}") String driverUrl) {
        this.assignments = assignments;
        this.deliveryClient = builder.baseUrl(deliveryUrl).build();
        this.driverClient = builder.baseUrl(driverUrl).build();
    }

    @Transactional
    public void process(DeliveryAssignmentRequested request) {
        Map<?, ?> delivery = deliveryClient.get()
                .uri("/api/deliveries/{id}", request.deliveryId())
                .retrieve()
                .body(Map.class);
        if (delivery == null
                || !request.trackingCode().equals(delivery.get("trackingCode"))) {
            throw new AmqpRejectAndDontRequeueException("Không tìm thấy đơn giao hàng tương ứng với sự kiện.");
        }

        if (assignments.existsByDeliveryIdAndStatus(request.deliveryId(), "ASSIGNED")) {
            return;
        }

        String deliveryStatus = String.valueOf(delivery.get("status"));
        if (List.of("DELIVERED", "CANCELLED", "FAILED").contains(deliveryStatus)) {
            return;
        }

        List<DriverAvailability> availableDrivers = driverClient.get()
                .uri("/api/drivers")
                .retrieve()
                .body(new ParameterizedTypeReference<List<DriverAvailability>>() {
                });
        DriverAvailability driver = availableDrivers == null ? null : availableDrivers.stream()
                .filter(DriverAvailability::active)
                .filter(DriverAvailability::available)
                .findFirst()
                .orElse(null);

        if (driver == null) {
            updateDeliveryStatus(request.deliveryId(), "ASSIGNMENT_PENDING",
                    "Đang chờ tài xế nhận đơn.");
            System.out.println("Consumer - Chưa có tài xế sẵn sàng cho " + request.trackingCode());
            return;
        }

        driverClient.patch()
                .uri("/api/drivers/{id}/availability", driver.id())
                .body(Map.of("available", false))
                .retrieve()
                .toBodilessEntity();
        assignments.save(new AssignmentEntity(
                request.deliveryId(), driver.id(), "ASSIGNED", Instant.now()));
        updateDeliveryStatus(request.deliveryId(), "ASSIGNED",
                "Đơn được tự động phân công cho tài xế #" + driver.id() + ".");
        System.out.println("Consumer - Đã phân công " + request.trackingCode()
                + " cho tài xế #" + driver.id());
    }

    private void updateDeliveryStatus(long deliveryId, String status, String note) {
        deliveryClient.patch()
                .uri("/api/deliveries/{id}/status", deliveryId)
                .body(Map.of("status", status, "note", note))
                .retrieve()
                .toBodilessEntity();
    }
}
