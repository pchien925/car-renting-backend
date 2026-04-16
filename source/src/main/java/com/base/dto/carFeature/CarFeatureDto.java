package com.base.dto.carFeature;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CarFeatureDto {
    @JsonWebString
    private Long id;

    private String name;

    private String description;

    private String logoUrl;

    private Integer status;

    private Date createdDate;

    private Date modifiedDate;
}

