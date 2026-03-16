package com.base.request.catogory;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateCategoryRequest {
    @NotEmpty(message = "Category name cannot be empty")
    private String name;
    private String description;
    private String imageUrl;
    private Integer ordering;
    @NotNull(message = "Kind cannot be null")
    private Integer kind;
    private Long parentId;
}
