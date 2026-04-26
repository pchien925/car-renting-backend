package com.base.request.address;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class CreateAddressRequest {

    @NotBlank(message = "Address cannot be blank")
    @Size(max = 255, message = "Address must be less than or equal to 255 characters")
    private String address;

    @NotBlank(message = "Name cannot be blank")
    @Size(max = 255, message = "Name must be less than or equal to 255 characters")
    private String name;

    @NotBlank(message = "Phone cannot be blank")
    @Size(max = 20, message = "Phone must be less than or equal to 20 characters")
    private String phone;

    private BigDecimal lat;

    private BigDecimal lon;

    private Long wardId;

    private Long districtId;

    private Long provinceId;
}

