package com.example.deliverymanagement.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliverymanagement.config.ResourceNotFoundException;
import com.example.deliverymanagement.dto.PaymentRequest;
import com.example.deliverymanagement.dto.PaymentResponse;
import com.example.deliverymanagement.entity.Delivery;
import com.example.deliverymanagement.entity.Payment;
import com.example.deliverymanagement.repository.DeliveryRepository;
import com.example.deliverymanagement.repository.PaymentRepository;

@Service
@Transactional
public class PaymentService {
    private final PaymentRepository payments;
    private final DeliveryRepository deliveries;

    public PaymentService(PaymentRepository payments, DeliveryRepository deliveries) {
        this.payments = payments;
        this.deliveries = deliveries;
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> findAll() {
        return payments.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse findById(Long id) {
        return toResponse(getPayment(id));
    }

    public PaymentResponse create(PaymentRequest request) {
        Delivery delivery = getDelivery(request.deliveryId());
        String method = normalizeMethod(request.method());
        Payment payment = new Payment();
        payment.setDelivery(delivery);
        payment.setAmount(request.amount());
        payment.setMethod(method);
        payment.setStatus("COD".equals(method) ? "COD_PENDING" : "PENDING");
        return toResponse(payments.save(payment));
    }

    public PaymentResponse update(Long id, PaymentRequest request) {
        Payment payment = getPayment(id);
        payment.setDelivery(getDelivery(request.deliveryId()));
        payment.setAmount(request.amount());
        payment.setMethod(normalizeMethod(request.method()));
        if (request.status() != null && !request.status().isBlank()) {
            setStatus(payment, request.status());
        }
        return toResponse(payments.save(payment));
    }

    public PaymentResponse updateStatus(Long id, String status) {
        Payment payment = getPayment(id);
        setStatus(payment, status);
        return toResponse(payments.save(payment));
    }

    public void delete(Long id) {
        payments.delete(getPayment(id));
    }

    private void setStatus(Payment payment, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!List.of("PENDING", "PAID", "COD_PENDING", "COD_RECONCILED", "REFUNDED").contains(normalized)) {
            throw new IllegalArgumentException("Trạng thái thanh toán không hợp lệ.");
        }
        if (("COD_PENDING".equals(normalized) || "COD_RECONCILED".equals(normalized))
                && !"COD".equals(payment.getMethod())) {
            throw new IllegalArgumentException("Trạng thái COD chỉ áp dụng cho giao dịch COD.");
        }
        payment.setStatus(normalized);
        payment.setPaidAt("PAID".equals(normalized) || "COD_RECONCILED".equals(normalized)
                ? LocalDateTime.now() : null);
    }

    private String normalizeMethod(String method) {
        String normalized = method == null ? "" : method.trim().toUpperCase(Locale.ROOT);
        if (!List.of("ONLINE", "COD").contains(normalized)) {
            throw new IllegalArgumentException("Phương thức thanh toán chỉ nhận ONLINE hoặc COD.");
        }
        return normalized;
    }

    private Payment getPayment(Long id) {
        return payments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thanh toán có mã " + id + "."));
    }

    private Delivery getDelivery(Long id) {
        return deliveries.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng có mã " + id + "."));
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getDelivery().getId(),
                payment.getDelivery().getTrackingCode(), payment.getAmount(), payment.getMethod(),
                payment.getStatus(), payment.getPaidAt(), payment.getCreatedAt());
    }
}
