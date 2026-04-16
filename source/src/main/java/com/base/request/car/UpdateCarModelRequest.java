package com.base.request.car;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateCarModelRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotBlank(message = "Name cannot be blank")
    @Size(max = 255, message = "Name must be less than or equal to 255 characters")
    private String name;

    @NotNull(message = "Seat count cannot be null")
    private Integer seatCount;

    @Size(max = 255, message = "Image URL must be less than or equal to 255 characters")
    private String imageUrl;

    @NotNull(message = "Brand id cannot be null")
    private Long brandId;

    private Integer status;
}

