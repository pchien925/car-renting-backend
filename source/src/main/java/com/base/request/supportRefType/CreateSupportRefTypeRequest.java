package com.base.request.supportRefType;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CreateSupportRefTypeRequest {
    @NotBlank(message = "Entity name cannot be empty")
    private String entityName;

    @NotBlank(message = "Display name cannot be empty")
    private String displayName;
}