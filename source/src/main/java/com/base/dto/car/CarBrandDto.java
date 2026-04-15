package com.base.dto.car;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CarBrandDto {
    @JsonWebString
    private Long id;

    private String name;

    private String logoUrl;

    private String description;

    private Integer status;

    private Date createdDate;

    private Date modifiedDate;
}
