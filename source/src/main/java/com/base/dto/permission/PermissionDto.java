package com.base.dto.permission;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionDto {
    @JsonWebString
    private Long id;
    private String name;
    private String action;
    private String description;
    private String nameGroup;
    private String pCode;
}
