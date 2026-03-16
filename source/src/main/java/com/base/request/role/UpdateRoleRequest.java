package com.base.request.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UpdateRoleRequest {
    @NotNull(message = "id can't not be null")
    private Long id;

    @NotBlank(message = "name can't not be null")
    private String name;

    private String description;

    @NotNull(message = "permissions cant not be null")
    private Long[] permissions;

    private Integer status;
}
