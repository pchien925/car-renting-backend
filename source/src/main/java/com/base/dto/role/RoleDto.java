package com.base.dto.role;

import com.base.dto.permission.PermissionDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RoleDto {
    @JsonWebString
    private Long id;
    private String name;
    private String description;
    private int kind;
    private Boolean isSystemRole;
    private List<PermissionDto> permissions;
    private int status;
}
