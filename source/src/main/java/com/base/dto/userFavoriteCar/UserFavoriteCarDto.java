package com.base.dto.userFavoriteCar;

import com.base.dto.car.CarDto;
import com.base.dto.user.UserDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserFavoriteCarDto {
    @JsonWebString
    private Long id;

    private UserDto user;

    private CarDto car;

    private Integer status;

    private Date createdDate;
}
