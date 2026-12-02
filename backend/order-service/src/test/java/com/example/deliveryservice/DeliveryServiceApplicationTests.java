package com.example.deliveryservice;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.deliveryservice.client.CustomerClient;
import com.example.deliveryservice.dto.CustomerResponse;
import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.entity.DeliveryRatingEntity;
import com.example.deliveryservice.service.DeliveryService;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = DeliveryServiceApplication.class)
@AutoConfigureMockMvc
class DeliveryServiceApplicationTests {
    @Autowired
    private DeliveryService deliveries;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerClient customers;

    @org.junit.jupiter.api.BeforeEach
    void customerServiceReturnsCustomerForKnownIds() {
        when(customers.getById(anyLong()))
                .thenAnswer(invocation -> new CustomerResponse(invocation.getArgument(0), "Test Customer",
                        "0900000000", "test@example.com", "Ha Noi", java.util.List.of("Ha Noi")));
    }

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

    @Test
    void invalidDeliveryRequestReturnsValidationErrorsWithoutCallingCustomerService() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":0,\"pickupAddress\":\" \",\"deliveryAddress\":\"\",\"weight\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ"))
                .andExpect(jsonPath("$.errors.customerId").exists())
                .andExpect(jsonPath("$.errors.weight").exists());
    }

    @Test
    void creatingDeliveryValidatesCustomerThroughCustomerService() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":7,\"pickupAddress\":\"Pickup\",\"deliveryAddress\":\"Drop-off\",\"weight\":1.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(7))
                .andExpect(jsonPath("$.trackingCode").isNotEmpty());

        verify(customers).getById(7);
    }
}
