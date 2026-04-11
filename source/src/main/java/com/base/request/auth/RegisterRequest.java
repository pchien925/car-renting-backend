package com.base.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class RegisterRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be between 6 and 20 characters")
    private String password;

    @NotBlank(message = "Username is required")
    private String userName;

    @NotEmpty(message = "FullName is required")
    private String fullName;

    @NotEmpty(message = "Phone is required")
    private String phone;
}
