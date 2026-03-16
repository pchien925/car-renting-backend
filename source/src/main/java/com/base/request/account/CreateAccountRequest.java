package com.base.request.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateAccountRequest {
    @NotBlank(message = "username cant not be blank")
    private String username;
    @Email
    private String email;
    private String phone;
    @NotBlank(message = "password cant not be blank")
    private String password;
    @NotNull(message = "kind cant not be null")
    private Integer kind;
    @NotEmpty(message = "fullName cant not be null")
    private String fullName;
    private String avatarPath;
    @NotNull(message = "status cant not be null")
    private Integer status;
}
