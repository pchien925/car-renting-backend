package com.base.dto.account;

import com.base.validation.JsonWebString;
import lombok.Data;

@Data
public class AccountDto {
    @JsonWebString
    private Long id;
    private int kind;
    private String username;
    private String phone;
    private String email;
    private String fullName;
    private String avatarPath;
    private Boolean isSuperAdmin;
}