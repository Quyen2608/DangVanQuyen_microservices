package employee_service;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {
    private final EmployeeRepository employees;

    public EmployeeController(EmployeeRepository employees) {
        this.employees = employees;
    }

    @GetMapping
    public List<Employee> getEmployees() {
        return employees.findAll().stream().sorted(Comparator.comparing(EmployeeEntity::getId))
                .map(this::toEmployee).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable long id) {
        return employees.findById(id).map(this::toEmployee).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody EmployeeRequest request) {
        if (!isValid(request, true)) return ResponseEntity.badRequest().build();
        if (employees.findByEmailIgnoreCase(request.email().trim()).isPresent()) {
            return ResponseEntity.status(409).body("Email đã tồn tại.");
        }
        EmployeeEntity entity = new EmployeeEntity(request.name().trim(), request.email().trim(),
                request.phone().trim(), request.role().trim().toUpperCase(), request.active() == null || request.active(),
                request.password() == null ? null : PasswordHasher.hash(request.password()));
        return ResponseEntity.status(201).body(toEmployee(employees.save(entity)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable long id, @RequestBody EmployeeRequest request) {
        if (!isValid(request, false)) return ResponseEntity.badRequest().build();
        EmployeeEntity entity = employees.findById(id).orElse(null);
        if (entity == null) return ResponseEntity.notFound().build();
        if (employees.findByEmailIgnoreCase(request.email().trim())
                .filter(existing -> !existing.getId().equals(id)).isPresent()) {
            return ResponseEntity.status(409).body("Email đã tồn tại.");
        }
        entity.update(request.name().trim(), request.email().trim(), request.phone().trim(),
                request.role().trim().toUpperCase(), request.active() == null || request.active());
        if (request.password() != null && !request.password().isBlank()) {
            entity.setPasswordHash(PasswordHasher.hash(request.password()));
        }
        return ResponseEntity.ok(toEmployee(employees.save(entity)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable long id) {
        if (!employees.existsById(id)) return ResponseEntity.notFound().build();
        employees.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request == null || request.email() == null || request.password() == null) {
            return ResponseEntity.badRequest().build();
        }
        return employees.findByEmailIgnoreCase(request.email().trim())
                .filter(EmployeeEntity::isActive)
                .filter(employee -> PasswordHasher.matches(request.password(), employee.getPasswordHash()))
                .<ResponseEntity<?>>map(employee -> ResponseEntity.ok(
                        new LoginResponse(employee.getId(), employee.getName(), employee.getEmail(), employee.getRole())))
                .orElseGet(() -> ResponseEntity.status(401).body("Email hoặc mật khẩu không đúng."));
    }

    private boolean isValid(EmployeeRequest request, boolean passwordOptional) {
        return request != null && hasText(request.name()) && hasText(request.email()) && request.email().contains("@")
                && hasText(request.phone()) && hasText(request.role())
                && (passwordOptional || request.password() == null || request.password().length() >= 8);
    }
    private boolean hasText(String value) { return value != null && !value.isBlank(); }
    private Employee toEmployee(EmployeeEntity entity) {
        return new Employee(entity.getId(), entity.getName(), entity.getEmail(), entity.getPhone(),
                entity.getRole(), entity.isActive());
    }

    public record Employee(long id, String name, String email, String phone, String role, boolean active) {}
    public record EmployeeRequest(String name, String email, String phone, String role, Boolean active, String password) {}
    public record LoginRequest(String email, String password) {}
    public record LoginResponse(long id, String name, String email, String role) {}
}
