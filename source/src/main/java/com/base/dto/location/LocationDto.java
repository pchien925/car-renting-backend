package com.base.dto.location;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationDto {
    @JsonWebString
    private Long id;
    private String name;
    private Integer kind;
    private String postalCode;
    private Integer status;
}
