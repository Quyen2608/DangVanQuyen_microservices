package com.example.deliveryservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.deliveryservice.dto.CustomerResponse;

@Component
public class CustomerClient {
    private final RestClient restClient;

    public CustomerClient(RestClient.Builder builder, @Value("${services.customer.url}") String serviceUrl) {
        this.restClient = builder.baseUrl(serviceUrl).build();
    }

    public CustomerResponse getById(long id) {
        CustomerResponse customer = restClient.get()
                .uri("/api/customers/{id}", id)
                .retrieve()
                .body(CustomerResponse.class);
        if (customer == null) {
            throw new IllegalStateException("Customer Service returned an empty customer response.");
        }
        return customer;
    }
}
