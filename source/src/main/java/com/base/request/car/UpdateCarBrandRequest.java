package com.base.request.car;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateCarBrandRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotBlank(message = "Name cannot be blank")
    @Size(max = 255, message = "Name must be less than or equal to 255 characters")
    private String name;

    @NotBlank(message = "Logo URL cannot be blank")
    @Size(max = 255, message = "Logo URL must be less than or equal to 255 characters")
    private String logoUrl;

    @Size(max = 255, message = "Description must be less than or equal to 255 characters")
    private String description;

    private Integer status;
}

