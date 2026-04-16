package com.base.dto.car;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class CarDto {
    @JsonWebString
    private Long id;

    private String plateNumber;

    private String color;

    private String yearProduced;

    private String description;

    private Boolean isDriverRent;

    private BigDecimal fuelConsumption;

    private Integer transmissionType;

    private Integer fuelType;

    @JsonWebString
    private Long modelId;

    @JsonWebString
    private Long ownerId;

    private Integer status;

    private Date createdDate;

    private Date modifiedDate;
}

