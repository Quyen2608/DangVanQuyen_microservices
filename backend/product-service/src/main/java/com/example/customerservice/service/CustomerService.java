package com.example.customerservice.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.customerservice.entity.CustomerEntity;
import com.example.customerservice.repository.CustomerRepository;

@Service
@Transactional
public class CustomerService {
    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    @Transactional(readOnly = true)
    public List<CustomerEntity> findAll() {
        return customers.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<CustomerEntity> findById(long id) {
        return customers.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<CustomerEntity> findByEmailIgnoreCase(String email) {
        return customers.findByEmailIgnoreCase(email);
    }

    public CustomerEntity create(String name, String phone, String email, String address, String passwordHash) {
        return customers.save(new CustomerEntity(name, phone, email, address, passwordHash));
    }

    public CustomerEntity update(CustomerEntity customer, String name, String phone, String email, String address) {
        customer.update(name, phone, email, address);
        return customers.save(customer);
    }

    public CustomerEntity save(CustomerEntity customer) {
        return customers.save(customer);
    }

    public boolean deleteById(long id) {
        if (!customers.existsById(id)) {
            return false;
        }
        customers.deleteById(id);
        return true;
    }
}
