package com.base.dto.userIdentificationLog;

import com.base.dto.user.UserDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserIdentificationLogDto {
    @JsonWebString
    private Long id;
    @JsonWebString
    private Long licenseId;
    private UserDto changeBy;
    private String reason;
    private Integer state;
    private Integer status;
}

