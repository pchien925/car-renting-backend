package com.base.request.userIdentification;

import com.base.validation.UserIdentificationState;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class VerifyUserIdentificationRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotNull(message = "State cannot be null")
    @UserIdentificationState
    private Integer state;

    private String reason;
}

