package driver_service;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<DriverEntity, Long> {
    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);
    boolean existsByVehiclePlateIgnoreCase(String vehiclePlate);
}
