package com.base.request.car;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CarDocumentCreateRequest(
    @NotBlank(message = "imageFront is required") String imageFront,
    @NotBlank(message = "imageBack is required") String imageBack,
    @NotBlank(message = "expiredDate is required") String expiredDate,
    @NotNull(message = "type is required") Integer type,
    @NotNull(message = "state is required") Integer state
) {
}
