package employee_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmployeeCreateRequest(
        @NotBlank(message = "Tên nhân viên không được để trống")
        @Size(max = 120, message = "Tên tối đa 120 ký tự")
        String name,
        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        @Size(max = 160, message = "Email tối đa 160 ký tự")
        String email,
        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^[+0-9() .-]{8,30}$", message = "Số điện thoại không hợp lệ")
        String phone,
        @NotBlank(message = "Vai trò không được để trống")
        @Pattern(regexp = "(?i)ADMIN|STAFF", message = "Vai trò chỉ nhận ADMIN hoặc STAFF")
        String role,
        Boolean active,
        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 8, max = 100, message = "Mật khẩu phải có từ 8 đến 100 ký tự")
        String password) {
}
