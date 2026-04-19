package com.base.dto.carModel;

import com.base.dto.carBrand.CarBrandDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarModelDto {
    @JsonWebString
    private Long id;

    private String name;

    private Integer seatCount;

    private String imageUrl;

    private CarBrandDto brand;

    private Integer status;
}
