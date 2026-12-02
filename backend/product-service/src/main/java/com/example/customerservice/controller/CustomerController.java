package com.example.customerservice.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.customerservice.config.PasswordHasher;
import com.example.customerservice.dto.AddressRequest;
import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.dto.CustomerResponse;
import com.example.customerservice.dto.LoginRequest;
import com.example.customerservice.dto.LoginResponse;
import com.example.customerservice.dto.RegistrationRequest;
import com.example.customerservice.entity.CustomerEntity;
import com.example.customerservice.exception.ConflictException;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customers;

    public CustomerController(CustomerService customers) {
        this.customers = customers;
    }

    @GetMapping
    public List<CustomerResponse> getCustomers(@RequestParam(required = false) String q) {
        return customers.findAll().stream()
                .filter(customer -> q == null || q.isBlank()
                        || customer.getName().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))
                        || customer.getPhone().contains(q)
                        || customer.getEmail().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(CustomerEntity::getId))
                .map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable long id) {
        return customers.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng: " + id));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        ensureEmailAvailable(request.email(), null);
        CustomerEntity entity = customers.create(request.name().trim(), request.phone().trim(),
                request.email().trim(), request.address().trim(), null);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(entity));
    }

    @PostMapping("/register")
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody RegistrationRequest request) {
        ensureEmailAvailable(request.email(), null);
        CustomerEntity entity = customers.create(request.name().trim(), request.phone().trim(),
                request.email().trim(), request.address().trim(), PasswordHasher.hash(request.password()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(entity));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return customers.findByEmailIgnoreCase(request.email().trim())
                .filter(customer -> PasswordHasher.matches(request.password(), customer.getPasswordHash()))
                .map(customer -> ResponseEntity.ok(
                        new LoginResponse(customer.getId(), customer.getName(), customer.getEmail(), "CLIENT")))
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng."));
    }

    @PutMapping("/{id}")
    public CustomerResponse updateCustomer(@PathVariable long id, @Valid @RequestBody CustomerRequest request) {
        CustomerEntity entity = customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng: " + id));
        ensureEmailAvailable(request.email(), id);
        entity = customers.update(entity, request.name().trim(), request.phone().trim(),
                request.email().trim(), request.address().trim());
        return toResponse(entity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable long id) {
        if (!customers.deleteById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng: " + id);
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/addresses")
    public ResponseEntity<CustomerResponse> addAddress(
            @PathVariable long id, @Valid @RequestBody AddressRequest request) {
        CustomerEntity entity = customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng: " + id));
        entity.getAddresses().add(request.address().trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(customers.save(entity)));
    }

    @DeleteMapping("/{id}/addresses/{index}")
    public CustomerResponse removeAddress(@PathVariable long id, @PathVariable int index) {
        CustomerEntity entity = customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng: " + id));
        if (index < 0 || index >= entity.getAddresses().size()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Vị trí địa chỉ không hợp lệ.");
        }
        entity.getAddresses().remove(index);
        return toResponse(customers.save(entity));
    }

    private void ensureEmailAvailable(String email, Long currentCustomerId) {
        customers.findByEmailIgnoreCase(email.trim())
                .filter(existing -> !existing.getId().equals(currentCustomerId))
                .ifPresent(existing -> {
                    throw new ConflictException("Email đã được đăng ký.");
                });
    }

    private CustomerResponse toResponse(CustomerEntity entity) {
        return new CustomerResponse(entity.getId(), entity.getName(), entity.getPhone(), entity.getEmail(),
                entity.getAddress(), List.copyOf(entity.getAddresses()));
    }
}
