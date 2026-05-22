package com.base.request.car;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CreateCarImageRequest {
    @NotBlank(message = "Image cannot be blank")
    private String imageUrl;

    private Boolean isThumbnail;

    private Integer ordering;
}
