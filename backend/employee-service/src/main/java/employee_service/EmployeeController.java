package employee_service;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import employee_service.dto.EmployeeCreateRequest;
import employee_service.dto.EmployeeResponse;
import employee_service.dto.EmployeeUpdateRequest;
import employee_service.dto.LoginRequest;
import employee_service.dto.LoginResponse;
import employee_service.exception.ConflictException;
import employee_service.exception.ResourceNotFoundException;
import employee_service.exception.UnauthorizedException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeRepository employees;

    public EmployeeController(EmployeeRepository employees) {
        this.employees = employees;
    }

    @GetMapping
    public List<EmployeeResponse> getEmployees() {
        return employees.findAll().stream().sorted(Comparator.comparing(EmployeeEntity::getId))
                .map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public EmployeeResponse getEmployee(@PathVariable long id) {
        return employees.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + id));
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeCreateRequest request) {
        ensureEmailAvailable(request.email(), null);
        EmployeeEntity entity = new EmployeeEntity(request.name().trim(), request.email().trim(),
                request.phone().trim(), request.role().trim().toUpperCase(),
                request.active() == null || request.active(), PasswordHasher.hash(request.password()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(employees.save(entity)));
    }

    @PutMapping("/{id}")
    public EmployeeResponse updateEmployee(@PathVariable long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        EmployeeEntity entity = employees.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + id));
        ensureEmailAvailable(request.email(), id);
        entity.update(request.name().trim(), request.email().trim(), request.phone().trim(),
                request.role().trim().toUpperCase(), request.active() == null || request.active());
        if (request.password() != null && !request.password().isBlank()) {
            entity.setPasswordHash(PasswordHasher.hash(request.password()));
        }
        return toResponse(employees.save(entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable long id) {
        if (!employees.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy nhân viên: " + id);
        }
        employees.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return employees.findByEmailIgnoreCase(request.email().trim())
                .filter(EmployeeEntity::isActive)
                .filter(employee -> PasswordHasher.matches(request.password(), employee.getPasswordHash()))
                .map(employee -> new LoginResponse(employee.getId(), employee.getName(),
                        employee.getEmail(), employee.getRole()))
                .orElseThrow(() -> new UnauthorizedException("Email hoặc mật khẩu không đúng."));
    }

    private void ensureEmailAvailable(String email, Long currentEmployeeId) {
        employees.findByEmailIgnoreCase(email.trim())
                .filter(existing -> !existing.getId().equals(currentEmployeeId))
                .ifPresent(existing -> {
                    throw new ConflictException("Email đã tồn tại.");
                });
    }

    private EmployeeResponse toResponse(EmployeeEntity entity) {
        return new EmployeeResponse(entity.getId(), entity.getName(), entity.getEmail(), entity.getPhone(),
                entity.getRole(), entity.isActive());
    }
}
