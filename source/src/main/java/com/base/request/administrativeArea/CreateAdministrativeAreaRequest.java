package com.base.request.administrativeArea;

import com.base.validation.AdministrativeAreaKind;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateAdministrativeAreaRequest {
    @NotEmpty(message = "Administrative area name cannot be empty")
    private String name;

    private String postalCode;

    @NotNull(message = "kind cant not be null")
    @AdministrativeAreaKind(message = "Administrative area kind invalid")
    private Integer kind;

    private Long parentId;
}