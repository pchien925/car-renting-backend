package com.base.dto.carBrand;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarBrandDto {
    @JsonWebString
    private Long id;

    private String name;

    private String logoUrl;

    private String description;

    private Integer status;
}
