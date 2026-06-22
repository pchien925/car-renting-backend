package com.base.request.supportRefType;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSupportRefTypeRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    private String entityName;

    private String displayName;
}