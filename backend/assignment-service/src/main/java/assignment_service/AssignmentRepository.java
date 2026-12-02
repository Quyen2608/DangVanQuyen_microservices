package assignment_service;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<AssignmentEntity, Long> {
    boolean existsByDeliveryIdAndStatus(long deliveryId, String status);
}
