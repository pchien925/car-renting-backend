package com.base.request.administrativeArea;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAdministrativeAreaRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;
    private String name;
    private String postalCode;
    private Integer status;
    private Long parentId;
}