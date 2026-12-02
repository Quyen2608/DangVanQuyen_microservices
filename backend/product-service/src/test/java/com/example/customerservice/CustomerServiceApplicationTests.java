package com.example.customerservice;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.customerservice.entity.CustomerEntity;
import com.example.customerservice.service.CustomerService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = CustomerServiceApplication.class)
@AutoConfigureMockMvc
class CustomerServiceApplicationTests {
    @Autowired
    private CustomerService customers;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void customerCanBeCreatedFoundAndDeletedThroughService() {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        CustomerEntity created = customers.create("Test Customer", "0900000000",
                email, "Ha Noi", null);

        assertEquals(created.getId(), customers.findByEmailIgnoreCase(email).orElseThrow().getId());
        assertTrue(customers.deleteById(created.getId()));
        assertFalse(customers.findById(created.getId()).isPresent());
    }

    @Test
    void missingCustomerReturnsStructuredNotFoundResponse() throws Exception {
        mockMvc.perform(get("/api/customers/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Không tìm thấy khách hàng: " + Long.MAX_VALUE));
    }

    @Test
    void invalidCustomerRequestReturnsFieldValidationErrors() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"phone\":\"x\",\"email\":\"bad\",\"address\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }
}
