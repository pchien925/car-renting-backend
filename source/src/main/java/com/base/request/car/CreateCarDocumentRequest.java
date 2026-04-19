package com.base.request.car;

import com.base.validation.CarDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.Date;

@Getter
public class CreateCarDocumentRequest {
    @NotBlank(message = "Image front cannot be blank")
    private String imageFront;

    @NotBlank(message = "Image back cannot be blank")
    private String imageBack;

    @NotNull(message = "Expiry date cannot be null")
    private Date expiryDate;

    @NotNull(message = "Type cannot be null")
    @CarDocumentType
    private Integer type;

    @NotNull(message = "Car id cannot be null")
    private Long carId;
}

