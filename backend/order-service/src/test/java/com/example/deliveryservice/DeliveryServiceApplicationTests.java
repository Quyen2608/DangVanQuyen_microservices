package com.example.deliveryservice;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.deliveryservice.client.CustomerClient;
import com.example.deliveryservice.dto.CustomerResponse;
import com.example.deliveryservice.dto.EmailNotification;
import com.example.deliveryservice.entity.DeliveryEntity;
import com.example.deliveryservice.entity.DeliveryRatingEntity;
import com.example.deliveryservice.messaging.EmailProducer;
import com.example.deliveryservice.service.DeliveryService;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = DeliveryServiceApplication.class)
@AutoConfigureMockMvc
class DeliveryServiceApplicationTests {
    @Autowired
    private DeliveryService deliveries;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JacksonJsonMessageConverter rabbitMessageConverter;

    @MockitoBean
    private CustomerClient customers;

    @MockitoBean
    private EmailProducer emailProducer;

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

    @Test
    void rabbitStringDemoQueuesEmailWithoutWaitingForConsumer() throws Exception {
        mockMvc.perform(post("/api/demo/order"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("đưa vào RabbitMQ")));

        verify(emailProducer).sendMessage("Gửi Email xác nhận đơn hàng");
    }

    @Test
    void asyncEmailDemoRespondsBeforeBackgroundEmailCompletes() throws Exception {
        long start = System.nanoTime();

        mockMvc.perform(post("/api/demo/order/asynchronous"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("đang được xử lý nền")));

        long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
        assertTrue(elapsedMillis < 4500, "Client should not wait for the five-second email task.");
    }

    @Test
    void invalidJsonNotificationIsRejectedBeforePublishing() throws Exception {
        mockMvc.perform(post("/api/demo/order/json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recipient\":\"not-an-email\",\"subject\":\"\",\"message\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.recipient").exists())
                .andExpect(jsonPath("$.errors.subject").exists());

        org.mockito.Mockito.verifyNoInteractions(emailProducer);
    }

    @Test
    void rabbitJsonConverterSerializesAndRestoresNotificationDto() {
        EmailNotification notification = new EmailNotification(
                "student@example.com", "Order update", "Your order is accepted.", Instant.parse("2026-01-01T00:00:00Z"));
        Message message = rabbitMessageConverter.toMessage(notification, new MessageProperties());

        String json = new String(message.getBody(), StandardCharsets.UTF_8);
        assertTrue(json.contains("\"recipient\":\"student@example.com\""));
        assertEquals(notification, rabbitMessageConverter.fromMessage(message));
    }
}
