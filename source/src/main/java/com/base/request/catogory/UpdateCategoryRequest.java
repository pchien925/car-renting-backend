package com.base.request.catogory;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCategoryRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Integer ordering;
    private Long parentId;
}