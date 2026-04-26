package com.base.dto.address;

import com.base.dto.administrativeArea.AdministrativeAreaDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AddressDto {
    @JsonWebString
    private Long id;

    private String address;

    private String name;

    private String phone;

    private BigDecimal lat;

    private BigDecimal lon;

    private AdministrativeAreaDto ward;

    private AdministrativeAreaDto district;

    private AdministrativeAreaDto province;
}

