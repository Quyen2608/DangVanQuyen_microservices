package employee_service.dto;

public record EmployeeResponse(long id, String name, String email, String phone, String role, boolean active) {
}
