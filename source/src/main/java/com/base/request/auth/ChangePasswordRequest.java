package com.base.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class ChangePasswordRequest {
    @NotBlank(message = "Password cant not be blank")
    private String oldPassword;

    @NotBlank(message = "Password cant not be blank")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String newPassword;
}
