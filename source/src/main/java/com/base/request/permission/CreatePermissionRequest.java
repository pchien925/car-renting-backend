package com.base.request.permission;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;

@Getter
public class CreatePermissionRequest {
    @NotEmpty(message = "name cant not be null")
    private String name;

    @NotEmpty(message = "action cant not be null")
    private String action;

    @NotEmpty(message = "description cant not be null")
    private String description;

    @NotEmpty(message = "nameGroup cant not be null")
    private String nameGroup;

    @NotEmpty(message = "permissionCode cant not be null")
    private String pCode;
}
