package com.base.dto.carVerifyLog;

import com.base.dto.user.UserDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarVerifyLogDto {
    @JsonWebString
    private Long id;


    private String reason;

    private Integer state;

    private UserDto changeBy;
}

