package driver_service.dto;

import jakarta.validation.constraints.NotNull;

public record AvailabilityRequest(@NotNull(message = "Trạng thái sẵn sàng không được để trống") Boolean available) {
}
