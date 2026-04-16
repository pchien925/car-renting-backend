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

    private Integer state;

    @JsonWebString
    private Long carId;

    private Integer status;

    private Date createdDate;

    private Date modifiedDate;
}

