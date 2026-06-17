package com.base.dto.account;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountForTokenDto {
    private Long id;
    private int kind;
    private String username;
    private String email;
    private String fullName;
    private Boolean isSuperAdmin;
    private Long userId;
}
