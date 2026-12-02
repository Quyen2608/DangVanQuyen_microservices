package com.example.deliveryservice;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.entity.DeliveryRatingEntity;
import com.example.deliveryservice.service.DeliveryService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = DeliveryServiceApplication.class)
class DeliveryServiceApplicationTests {
    @Autowired
    private DeliveryService deliveries;

    @Test
    void deliveryServiceCreatesStatusHistoryAndRating() {
        DeliveryEntity created = deliveries.create(1, "Pickup", "Drop-off", new BigDecimal("1.50"));

        assertEquals("PENDING", created.getStatus());
        assertEquals(0, new BigDecimal("25000").compareTo(created.getFee()));
        assertEquals(1, deliveries.findStatusEvents(created.getId()).size());

        deliveries.updateStatus(created, "DELIVERED", "Test delivery completed");
        assertEquals(2, deliveries.findStatusEvents(created.getId()).size());

        DeliveryRatingEntity rating = deliveries.createRating(created.getId(), 1, null, 5, "Good");
        assertTrue(deliveries.findRating(created.getId()).isPresent());
        assertEquals(rating.getId(), deliveries.findRating(created.getId()).orElseThrow().getId());
    }

    @Test
    void deletingDeliveryAlsoDeletesItsHistoryAndRating() {
        DeliveryEntity created = deliveries.create(1, "Pickup", "Drop-off", new BigDecimal("1.50"));
        deliveries.createRating(created.getId(), 1, null, 5, "Test");

        deliveries.delete(created);

        assertTrue(deliveries.findById(created.getId()).isEmpty());
        assertTrue(deliveries.findStatusEvents(created.getId()).isEmpty());
        assertTrue(deliveries.findRating(created.getId()).isEmpty());
    }
}
