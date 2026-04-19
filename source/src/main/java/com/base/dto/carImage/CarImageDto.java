package com.base.dto.carImage;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CarImageDto {
    @JsonWebString
    private Long id;

    private String imageUrl;

    private Boolean isThumbnail;

    @JsonWebString
    private Long carId;
}

