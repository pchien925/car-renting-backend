package com.base.request.role;

import com.base.validation.RoleKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateRoleRequest {
    @NotBlank(message = "Name cant not be null")
    private String name;

    @NotBlank(message = "description cant not be null")
    private String description;

    @NotNull(message = "permissions cant not be null")
    private Long[] permissions;

    @NotNull(message = "kind cant not be null")
    @RoleKind(message = "Role kind invalid")
    private Integer kind;
}
