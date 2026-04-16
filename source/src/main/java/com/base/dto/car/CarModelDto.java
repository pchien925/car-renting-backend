package com.base.dto.car;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CarModelDto {
    @JsonWebString
    private Long id;

    private String name;

    private Integer seatCount;

    private String imageUrl;

    @JsonWebString
    private Long brandId;

    private Integer status;

    private Date createdDate;

    private Date modifiedDate;
}
