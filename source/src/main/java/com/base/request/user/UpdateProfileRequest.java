package com.base.request.user;

import com.base.request.address.CreateAddressRequest;
import jakarta.validation.Valid;
import lombok.Getter;

import java.util.Date;

@Getter
public class UpdateProfileRequest {
    private String fullName;
    private String phone;
    private String bio;
    private Date birthday;
    private String avatarUrl;
    private Integer gender;

    @Valid
    private CreateAddressRequest address;
}

