package com.base.request.car;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class VerifyCarDocumentRequest {
    @NotNull(message = "Car document id cannot be null")
    private Long id;

    @NotNull(message = "State cannot be null")
    private Integer state;

    private String reason;
}

