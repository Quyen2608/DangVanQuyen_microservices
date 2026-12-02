package driver_service;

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
@Table(name = "drivers")
public class DriverEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 30)
    private String phone;
    @Column(nullable = false, unique = true, length = 50)
    private String licenseNumber;
    @Column(nullable = false, length = 50)
    private String vehicleType;
    @Column(nullable = false, unique = true, length = 20)
    private String vehiclePlate;
    @Column(nullable = false)
    private boolean available = true;
    @Column(nullable = false)
    private boolean active = true;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "driver_zones", joinColumns = @JoinColumn(name = "driver_id"))
    @Column(name = "zone_name", nullable = false, length = 100)
    private List<String> zones = new ArrayList<>();

    protected DriverEntity() {
    }

    public DriverEntity(String name, String phone, String licenseNumber, String vehicleType, String vehiclePlate,
            List<String> zones, boolean available, boolean active) {
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
        this.vehicleType = vehicleType;
        this.vehiclePlate = vehiclePlate;
        if (zones != null) this.zones.addAll(zones);
        this.available = available;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getVehicleType() { return vehicleType; }
    public String getVehiclePlate() { return vehiclePlate; }
    public List<String> getZones() { return zones; }
    public boolean isAvailable() { return available; }
    public boolean isActive() { return active; }
    public void update(String name, String phone, String licenseNumber, String vehicleType, String vehiclePlate,
            List<String> zones, boolean active) {
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
        this.vehicleType = vehicleType;
        this.vehiclePlate = vehiclePlate;
        this.zones.clear();
        if (zones != null) this.zones.addAll(zones);
        this.active = active;
    }
    public void setAvailable(boolean available) { this.available = available; }
}
