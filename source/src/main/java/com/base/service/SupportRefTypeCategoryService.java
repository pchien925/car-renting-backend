package com.base.service;

import com.base.dto.supportRefTypeCategory.SupportRefTypeCategoryDto;
import com.base.request.supportRefTypeCategory.CreateSupportRefTypeCategoryRequest;

public interface SupportRefTypeCategoryService {
    SupportRefTypeCategoryDto create(CreateSupportRefTypeCategoryRequest request);

    void deleteByCategoryIdAndRefTypeId(Long categoryId, Long refTypeId);

    void delete(Long id);
}