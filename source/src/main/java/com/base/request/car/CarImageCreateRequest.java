package com.base.request.car;

import jakarta.validation.constraints.NotBlank;

public record CarImageCreateRequest(
    @NotBlank(message = "image is required") String image,
    Boolean isThumbnail
) {
}
