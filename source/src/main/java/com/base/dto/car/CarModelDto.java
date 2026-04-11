package com.base.dto.car;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class CarModelDto {
    @NotEmpty(message = "name is required")
    String name;
    @NotNull(message = "seat count is required")
    String seatCount;
}
