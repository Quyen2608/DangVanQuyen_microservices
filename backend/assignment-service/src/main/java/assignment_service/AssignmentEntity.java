package assignment_service;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "assignments")
public class AssignmentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private long deliveryId;
    @Column(nullable = false)
    private long driverId;
    @Column(nullable = false, length = 30)
    private String status = "ASSIGNED";
    @Column(nullable = false)
    private Instant assignedAt;

    protected AssignmentEntity() {
    }

    public AssignmentEntity(long deliveryId, long driverId, String status, Instant assignedAt) {
        this.deliveryId = deliveryId;
        this.driverId = driverId;
        this.status = status;
        this.assignedAt = assignedAt;
    }

    @PrePersist
    void setAssignedAt() { if (assignedAt == null) assignedAt = Instant.now(); }
    public Long getId() { return id; }
    public long getDeliveryId() { return deliveryId; }
    public long getDriverId() { return driverId; }
    public String getStatus() { return status; }
    public Instant getAssignedAt() { return assignedAt; }
    public void changeDriver(long driverId) { this.driverId = driverId; }
    public void recordResult(String status) { this.status = status; }
}
