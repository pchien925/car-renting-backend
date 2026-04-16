package com.base.request.car;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CarModelItemRequest(
    @NotBlank(message = "name is required") String name,
    @NotNull(message = "seat count is required") Integer seatCount
) {}


