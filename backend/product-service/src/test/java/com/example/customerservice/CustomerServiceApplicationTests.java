package com.example.customerservice;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.customerservice.entity.CustomerEntity;
import com.example.customerservice.service.CustomerService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CustomerServiceApplication.class)
class CustomerServiceApplicationTests {
    @Autowired
    private CustomerService customers;

    @Test
    void customerCanBeCreatedFoundAndDeletedThroughService() {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        CustomerEntity created = customers.create("Test Customer", "0900000000",
                email, "Ha Noi", null);

        assertEquals(created.getId(), customers.findByEmailIgnoreCase(email).orElseThrow().getId());
        assertTrue(customers.deleteById(created.getId()));
        assertFalse(customers.findById(created.getId()).isPresent());
    }
}
