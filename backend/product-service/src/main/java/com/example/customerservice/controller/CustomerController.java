package com.example.customerservice.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.example.customerservice.config.PasswordHasher;
import com.example.customerservice.entity.CustomerEntity;
import com.example.customerservice.service.CustomerService;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
@Transactional
public class CustomerController {
    private final CustomerService customers;

    public CustomerController(CustomerService customers) {
        this.customers = customers;
    }

    @GetMapping
    public List<Customer> getCustomers(@RequestParam(required = false) String q) {
        return customers.findAll().stream()
                .filter(customer -> q == null || q.isBlank()
                        || customer.getName().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))
                        || customer.getPhone().contains(q)
                        || customer.getEmail().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(CustomerEntity::getId))
                .map(this::toCustomer).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable long id) {
        return customers.findById(id).map(this::toCustomer).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody CustomerRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        if (customers.findByEmailIgnoreCase(request.email().trim()).isPresent()) {
            return ResponseEntity.status(409).build();
        }
        CustomerEntity entity = customers.create(request.name().trim(), request.phone().trim(),
                request.email().trim(), request.address().trim(), null);
        return ResponseEntity.status(201).body(toCustomer(entity));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequest request) {
        if (request == null || !isValid(new CustomerRequest(request.name(), request.phone(),
                request.email(), request.address())) || request.password() == null || request.password().length() < 8) {
            return ResponseEntity.badRequest().body("Thông tin không hợp lệ hoặc mật khẩu dưới 8 ký tự.");
        }
        if (customers.findByEmailIgnoreCase(request.email().trim()).isPresent()) {
            return ResponseEntity.status(409).body("Email đã được đăng ký.");
        }
        CustomerEntity entity = customers.create(request.name().trim(), request.phone().trim(),
                request.email().trim(), request.address().trim(), PasswordHasher.hash(request.password()));
        return ResponseEntity.status(201).body(toCustomer(entity));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request == null || request.email() == null || request.password() == null) {
            return ResponseEntity.badRequest().build();
        }
        return customers.findByEmailIgnoreCase(request.email().trim())
                .filter(customer -> PasswordHasher.matches(request.password(), customer.getPasswordHash()))
                .<ResponseEntity<?>>map(customer -> ResponseEntity.ok(
                        new LoginResponse(customer.getId(), customer.getName(), customer.getEmail(), "CLIENT")))
                .orElseGet(() -> ResponseEntity.status(401).body("Email hoặc mật khẩu không đúng."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable long id, @RequestBody CustomerRequest request) {
        if (!isValid(request)) return ResponseEntity.badRequest().build();
        CustomerEntity entity = customers.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (customers.findByEmailIgnoreCase(request.email().trim())
                .filter(existing -> !existing.getId().equals(id)).isPresent()) {
            return ResponseEntity.status(409).build();
        }
        entity = customers.update(entity, request.name().trim(), request.phone().trim(),
                request.email().trim(), request.address().trim());
        return ResponseEntity.ok(toCustomer(entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable long id) {
        if (!customers.deleteById(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/addresses")
    public ResponseEntity<Customer> addAddress(@PathVariable long id, @RequestBody AddressRequest request) {
        CustomerEntity entity = customers.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (request == null || request.address() == null || request.address().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        entity.getAddresses().add(request.address().trim());
        return ResponseEntity.status(201).body(toCustomer(customers.save(entity)));
    }

    @DeleteMapping("/{id}/addresses/{index}")
    public ResponseEntity<Customer> removeAddress(@PathVariable long id, @PathVariable int index) {
        CustomerEntity entity = customers.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (index < 0 || index >= entity.getAddresses().size()) return ResponseEntity.badRequest().build();
        entity.getAddresses().remove(index);
        return ResponseEntity.ok(toCustomer(customers.save(entity)));
    }

    private boolean isValid(CustomerRequest request) {
        return request != null && hasText(request.name()) && hasText(request.phone())
                && hasText(request.email()) && request.email().contains("@") && hasText(request.address());
    }

    private boolean hasText(String value) { return value != null && !value.isBlank(); }

    private Customer toCustomer(CustomerEntity entity) {
        return new Customer(entity.getId(), entity.getName(), entity.getPhone(), entity.getEmail(),
                entity.getAddress(), entity.getAddresses());
    }

    public record Customer(long id, String name, String phone, String email, String address, List<String> addresses) {}
    public record CustomerRequest(String name, String phone, String email, String address) {}
    public record RegistrationRequest(String name, String phone, String email, String address, String password) {}
    public record LoginRequest(String email, String password) {}
    public record LoginResponse(long id, String name, String email, String role) {}
    public record AddressRequest(String address) {}
}
