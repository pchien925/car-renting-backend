package com.base.dto;

import com.base.dto.category.CategoryDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class HandoverFeeDto {

    @JsonWebString
    private Long id;

    private BigDecimal amount;

    private String description;

    private CategoryDto category;

    private Date createdDate;
}
