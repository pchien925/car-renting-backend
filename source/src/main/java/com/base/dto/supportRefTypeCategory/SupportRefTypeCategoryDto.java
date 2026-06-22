package com.base.dto.supportRefTypeCategory;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SupportRefTypeCategoryDto {
    @JsonWebString
    private Long id;

    @JsonWebString
    private Long categoryId;
    private String categoryName;

    @JsonWebString
    private Long refTypeId;
    private String refTypeName;
}