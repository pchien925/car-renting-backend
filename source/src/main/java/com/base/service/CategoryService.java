package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.category.CategoryDto;
import com.base.model.criteria.CategoryCriteria;
import com.base.request.catogory.CreateCategoryRequest;
import com.base.request.catogory.UpdateCategoryRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CategoryService {
    CategoryDto create(CreateCategoryRequest request);

    CategoryDto update(UpdateCategoryRequest request);

    CategoryDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CategoryDto>> list(CategoryCriteria criteria, Pageable pageable);

    ResponseListDto<List<CategoryDto>> autoComplete(CategoryCriteria criteria);
}
