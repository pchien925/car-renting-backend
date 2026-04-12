package com.base.dto.userIdentificationLog;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserIdentificationLogDto {
    @JsonWebString
    private Long id;
    private Long licenseId;
    private Long changeById;
    private String reason;
    private Integer state;
    private Integer status;
}

