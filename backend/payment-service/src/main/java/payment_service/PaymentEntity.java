package payment_service;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class PaymentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private long deliveryId;
    @Column(nullable = false)
    private long customerId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 20)
    private String method;
    @Column(nullable = false, length = 30)
    private String status;
    @Column(nullable = false)
    private Instant createdAt;
    private Instant paidAt;

    protected PaymentEntity() {
    }

    public PaymentEntity(long deliveryId, long customerId, BigDecimal amount, String method, String status, Instant createdAt) {
        this.deliveryId = deliveryId;
        this.customerId = customerId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.createdAt = createdAt;
    }

    @PrePersist
    void setCreatedAt() { if (createdAt == null) createdAt = Instant.now(); }
    public Long getId() { return id; }
    public long getDeliveryId() { return deliveryId; }
    public long getCustomerId() { return customerId; }
    public BigDecimal getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPaidAt() { return paidAt; }
    public void update(long deliveryId, long customerId, BigDecimal amount, String method, String status) {
        this.deliveryId = deliveryId;
        this.customerId = customerId;
        this.amount = amount;
        this.method = method;
        setStatus(status);
    }
    public void setStatus(String status) {
        this.status = status;
        this.paidAt = "PAID".equals(status) || "COD_RECONCILED".equals(status) ? Instant.now() : null;
    }
}
