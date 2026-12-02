package com.example.customerservice.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "lab2_customers")
public class CustomerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 30)
    private String phone;
    @Column(nullable = false, unique = true, length = 160)
    private String email;
    @Column(nullable = false, length = 500)
    private String address;
    @Column(length = 300)
    private String passwordHash;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "lab2_customer_addresses", joinColumns = @JoinColumn(name = "customer_id"))
    @Column(name = "saved_address", nullable = false, length = 500)
    private List<String> addresses = new ArrayList<>();

    protected CustomerEntity() {
    }

    public CustomerEntity(String name, String phone, String email, String address, String passwordHash) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.passwordHash = passwordHash;
        if (address != null && !address.isBlank()) {
            this.addresses.add(address);
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getPasswordHash() { return passwordHash; }
    public List<String> getAddresses() { return addresses; }

    public void update(String name, String phone, String email, String address) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
