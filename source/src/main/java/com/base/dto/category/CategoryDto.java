package com.base.dto.category;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryDto {
    @JsonWebString
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Integer ordering;
    private Integer kind;

    private CategoryDto parent;
}
