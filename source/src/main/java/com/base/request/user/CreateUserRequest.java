package com.base.request.user;

import com.base.validation.UserKind;
import jakarta.validation.constraints.*;
import lombok.Getter;

import java.util.Date;

@Getter
public class CreateUserRequest {
    @NotBlank(message = "Username cannot be blank")
    private String username;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email should be valid (ex: example@mail.com)")
    private String email;

    @NotNull(message = "Role ID is required")
    private Long roleId;

    @NotEmpty(message = "Full name cannot be empty")
    private String fullName;
    private String phone;
    private String bio;
    private Date birthday;
    private String avatarUrl;
    private Integer gender;

    @NotNull(message = "User kind is required")
    @UserKind(message = "User kind invalid")
    private Integer kind;
}
