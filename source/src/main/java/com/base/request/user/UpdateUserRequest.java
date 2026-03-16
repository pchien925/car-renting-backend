package com.base.request.user;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

@Getter
@Setter
public class UpdateUserRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;
    private String fullName;
    private String password;
    private String email;
    private String phone;
    private String bio;
    private Date birthday;
    private String avatarUrl;
    private Integer gender;

    private Long roleId;
}