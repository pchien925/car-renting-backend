package com.base.request.car;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class VerifyCarRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotNull(message = "State cannot be null")
    @Min(value = 2, message = "State must be 2 (verified) or 3 (rejected)")
    @Max(value = 3, message = "State must be 2 (verified) or 3 (rejected)")
    private Integer state;

    private String reason;
}

