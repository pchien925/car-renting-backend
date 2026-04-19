package com.base.dto.carDocument;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CarDocumentDto {
    @JsonWebString
    private Long id;

    private String imageFront;

    private String imageBack;

    private Date expiryDate;

    private Integer type;

    @JsonWebString
    private Long carId;
}

