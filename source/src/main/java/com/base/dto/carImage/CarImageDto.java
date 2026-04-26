package com.base.dto.carImage;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarImageDto {
    @JsonWebString
    private Long id;

    private String imageUrl;

    private Boolean isThumbnail;

    private Integer ordering;
}

