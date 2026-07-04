package com.base.dto.user;

import com.base.dto.address.AddressDto;
import com.base.dto.role.RoleDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserDto {
    @JsonWebString
    private Long id;

    private String username;
    private String email;
    private Boolean isSuperAdmin;
    private RoleDto role;

    private String fullName;
    private String phone;
    private String bio;
    private Date birthday;
    private String avatarUrl;
    private Integer gender;
    private Integer kind;
    private AddressDto address;

    private Double ratingAverage;
    private Integer ratingCount;
    private String ratingDistribution;
    private Integer totalBooking;

    private Integer status;
}
