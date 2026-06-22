package com.base.request.supportRefTypeCategory;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateSupportRefTypeCategoryRequest {
    @NotNull(message = "Category id cannot be null")
    private Long categoryId;

    @NotNull(message = "Ref type id cannot be null")
    private Long refTypeId;
}