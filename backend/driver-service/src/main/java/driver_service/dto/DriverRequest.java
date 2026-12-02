package driver_service.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DriverRequest(
        @NotBlank(message = "Tên tài xế không được để trống")
        @Size(max = 120, message = "Tên tài xế tối đa 120 ký tự")
        String name,
        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^[+0-9() .-]{8,30}$", message = "Số điện thoại không hợp lệ")
        String phone,
        @NotBlank(message = "Số giấy phép không được để trống")
        @Size(max = 50, message = "Số giấy phép tối đa 50 ký tự")
        String licenseNumber,
        @NotBlank(message = "Loại phương tiện không được để trống")
        @Size(max = 50, message = "Loại phương tiện tối đa 50 ký tự")
        String vehicleType,
        @NotBlank(message = "Biển số xe không được để trống")
        @Size(max = 20, message = "Biển số xe tối đa 20 ký tự")
        String vehiclePlate,
        @NotEmpty(message = "Cần ít nhất một khu vực hoạt động")
        @Size(max = 20, message = "Tối đa 20 khu vực hoạt động")
        List<@NotBlank @Size(max = 100) String> zones,
        Boolean active) {
}
