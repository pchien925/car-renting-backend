package com.base.dto.userIdentification;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserIdentificationDto {
    @JsonWebString
    private Long id;
    private String number;
    private Integer type;
    private String fullName;
    private Date dob;
    private String imageFront;
    private String imageBack;
    private Long verifiedById;
    private Date expiryDate;
    private Integer state;
    @JsonWebString
    private Long userId;
    private Integer status;
}

