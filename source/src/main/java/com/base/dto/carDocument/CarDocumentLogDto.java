package com.base.dto.carDocument;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CarDocumentLogDto {
    @JsonWebString
    private Long id;

    @JsonWebString
    private Long carDocumentId;

    @JsonWebString
    private Long changeById;

    private String reason;

    private Integer state;

    private Integer status;

    private Date createdDate;

    private Date modifiedDate;
}

