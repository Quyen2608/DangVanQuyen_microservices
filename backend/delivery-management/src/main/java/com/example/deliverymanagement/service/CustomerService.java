package com.example.deliverymanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliverymanagement.config.ResourceNotFoundException;
import com.example.deliverymanagement.dto.CustomerRequest;
import com.example.deliverymanagement.dto.CustomerResponse;
import com.example.deliverymanagement.entity.Customer;
import com.example.deliverymanagement.repository.CustomerRepository;

@Service
@Transactional
public class CustomerService {
    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return customers.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return toResponse(getCustomer(id));
    }

    public CustomerResponse create(CustomerRequest request) {
        if (customers.existsByEmailIgnoreCase(request.email().trim())) {
            throw new IllegalArgumentException("Email khách hàng đã tồn tại.");
        }
        Customer customer = new Customer();
        copyRequest(request, customer);
        return toResponse(customers.save(customer));
    }

    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getCustomer(id);
        customers.findByEmailIgnoreCase(request.email().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Email khách hàng đã được sử dụng.");
                });
        copyRequest(request, customer);
        return toResponse(customers.save(customer));
    }

    public void delete(Long id) {
        customers.delete(getCustomer(id));
    }

    private Customer getCustomer(Long id) {
        return customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng có mã " + id + "."));
    }

    private void copyRequest(CustomerRequest request, Customer customer) {
        customer.setFullName(request.fullName().trim());
        customer.setEmail(request.email().trim());
        customer.setPhone(request.phone().trim());
        customer.setAddress(request.address().trim());
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFullName(), customer.getEmail(),
                customer.getPhone(), customer.getAddress());
    }
}
