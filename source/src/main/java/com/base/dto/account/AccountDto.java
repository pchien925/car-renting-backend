package com.base.dto.account;

import lombok.Data;

@Data
public class AccountDto {
    private Long id;
    private int kind;
    private String username;
    private String phone;
    private String email;
    private String fullName;
    private String avatarPath;
    private Boolean isSuperAdmin;
}