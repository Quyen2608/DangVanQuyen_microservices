package com.example.deliverymanagement.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliverymanagement.config.ResourceNotFoundException;
import com.example.deliverymanagement.dto.DeliveryRequest;
import com.example.deliverymanagement.dto.DeliveryResponse;
import com.example.deliverymanagement.entity.Customer;
import com.example.deliverymanagement.entity.Delivery;
import com.example.deliverymanagement.repository.CustomerRepository;
import com.example.deliverymanagement.repository.DeliveryRepository;

@Service
@Transactional
public class DeliveryService {
    private static final BigDecimal BASE_FEE = new BigDecimal("15000.00");
    private static final BigDecimal FEE_PER_KILOGRAM = new BigDecimal("5000.00");

    private final DeliveryRepository deliveries;
    private final CustomerRepository customers;

    public DeliveryService(DeliveryRepository deliveries, CustomerRepository customers) {
        this.deliveries = deliveries;
        this.customers = customers;
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> findAll() {
        return deliveries.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DeliveryResponse findById(Long id) {
        return toResponse(getDelivery(id));
    }

    @Transactional(readOnly = true)
    public DeliveryResponse findByTrackingCode(String trackingCode) {
        Delivery delivery = deliveries.findByTrackingCode(trackingCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã vận đơn " + trackingCode + "."));
        return toResponse(delivery);
    }

    public DeliveryResponse create(DeliveryRequest request) {
        Customer customer = getCustomer(request.customerId());
        Delivery delivery = new Delivery();
        delivery.setTrackingCode(createTrackingCode());
        copyRequest(request, customer, delivery);
        delivery.setStatus("PENDING");
        return toResponse(deliveries.save(delivery));
    }

    public DeliveryResponse update(Long id, DeliveryRequest request) {
        Delivery delivery = getDelivery(id);
        Customer customer = getCustomer(request.customerId());
        copyRequest(request, customer, delivery);
        return toResponse(deliveries.save(delivery));
    }

    public DeliveryResponse updateStatus(Long id, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!List.of("PENDING", "ASSIGNED", "PICKED_UP", "IN_TRANSIT", "DELIVERED", "CANCELLED", "FAILED")
                .contains(normalized)) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ.");
        }
        Delivery delivery = getDelivery(id);
        delivery.setStatus(normalized);
        return toResponse(deliveries.save(delivery));
    }

    public void delete(Long id) {
        deliveries.delete(getDelivery(id));
    }

    private void copyRequest(DeliveryRequest request, Customer customer, Delivery delivery) {
        delivery.setCustomer(customer);
        delivery.setPickupAddress(request.pickupAddress().trim());
        delivery.setDestinationAddress(request.destinationAddress().trim());
        BigDecimal weight = request.weightKg().setScale(2, RoundingMode.HALF_UP);
        delivery.setWeightKg(weight);
        delivery.setFee(BASE_FEE.add(weight.setScale(0, RoundingMode.CEILING).multiply(FEE_PER_KILOGRAM)));
    }

    private Delivery getDelivery(Long id) {
        return deliveries.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng có mã " + id + "."));
    }

    private Customer getCustomer(Long id) {
        return customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng có mã " + id + "."));
    }

    private String createTrackingCode() {
        return "DLV" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 12).toUpperCase(Locale.ROOT);
    }

    private DeliveryResponse toResponse(Delivery delivery) {
        return new DeliveryResponse(delivery.getId(), delivery.getTrackingCode(),
                delivery.getCustomer().getId(), delivery.getCustomer().getFullName(),
                delivery.getPickupAddress(), delivery.getDestinationAddress(),
                delivery.getWeightKg(), delivery.getFee(), delivery.getStatus(), delivery.getCreatedAt());
    }
}
