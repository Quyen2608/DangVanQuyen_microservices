package com.example.deliverymanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.deliverymanagement.dto.CustomerRequest;
import com.example.deliverymanagement.dto.CustomerResponse;
import com.example.deliverymanagement.repository.CustomerRepository;
import com.example.deliverymanagement.service.CustomerService;

@SpringBootTest
@ActiveProfiles("test")
class CustomerServiceIntegrationTest {
    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void clearCustomers() {
        customerRepository.deleteAll();
    }

    @Test
    void createsAndReadsCustomerAndRejectsDuplicateEmail() {
        CustomerRequest request = new CustomerRequest(
                "Nguyen Van A", "a@example.com", "0900000000", "Ha Noi");

        CustomerResponse created = customerService.create(request);

        assertTrue(created.id() > 0);
        assertEquals("a@example.com", customerService.findById(created.id()).email());
        assertThrows(IllegalArgumentException.class, () -> customerService.create(request));
    }
}
