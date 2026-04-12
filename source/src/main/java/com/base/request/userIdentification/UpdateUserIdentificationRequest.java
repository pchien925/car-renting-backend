package com.base.request.userIdentification;

import com.base.validation.UserIdentificationState;
import com.base.validation.UserIdentificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.Date;

@Getter
public class UpdateUserIdentificationRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotBlank(message = "Number cannot be blank")
    private String number;

    @UserIdentificationType
    @NotNull(message = "Type cannot be null")
    private Integer type;

    @NotBlank(message = "Full name cannot be blank")
    private String fullName;

    @NotNull(message = "Dob cannot be null")
    private Date dob;

    @NotBlank(message = "Image front cannot be blank")
    private String imageFront;

    @NotBlank(message = "Image back cannot be blank")
    private String imageBack;
    private Long verifiedById;

    @NotNull(message = "Expiry date cannot be null")
    private Date expiryDate;

    @NotNull(message = "User id cannot be null")
    private Long userId;
}

