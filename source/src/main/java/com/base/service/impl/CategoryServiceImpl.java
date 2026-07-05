package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.category.CategoryDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CategoryMapper;
import com.base.model.Category;
import com.base.model.criteria.CategoryCriteria;
import com.base.repository.CategoryRepository;
import com.base.request.catogory.CreateCategoryRequest;
import com.base.request.catogory.UpdateCategoryRequest;
import com.base.service.ABasicService;
import com.base.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ABasicService implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryDto create(CreateCategoryRequest request) {
        Category category = categoryMapper.fromCreateRequestToEntity(request);

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new NotFoundException("Parent category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));

            if (!parent.getKind().equals(request.getKind())) {
                throw new BadRequestException("Child category must have the same kind as parent", ErrorCode.CATEGORY_ERROR_KIND_INVALID);
            }
            category.setParent(parent);
        }

        return categoryMapper.fromEntityToCategoryDto(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryDto update(UpdateCategoryRequest request) {
        Category category = categoryRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));

        if (request.getParentId() != null) {
            if (request.getParentId().equals(request.getId())) {
                throw new BadRequestException("Category cannot be its own parent", ErrorCode.CATEGORY_ERROR_INVALID_PARENT);
            }

            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new NotFoundException("Parent category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        categoryMapper.fromUpdateRequestToEntity(request, category);
        return categoryMapper.fromEntityToCategoryDto(categoryRepository.save(category));
    }

    @Override
    public CategoryDto getById(Long id) {
        return categoryRepository.findById(id)
                .map(categoryMapper::fromEntityToCategoryDto)
                .orElseThrow(() -> new NotFoundException("Category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));

        boolean hasChildren = categoryRepository.existsByParentId(id);
        if (hasChildren) {
            throw new BadRequestException("Cannot delete category that has sub-categories", ErrorCode.CATEGORY_ERROR_HAS_CHILDREN);
        }

        categoryRepository.delete(category);
    }

    @Override
    public ResponseListDto<List<CategoryDto>> list(CategoryCriteria criteria, Pageable pageable) {
        Page<Category> page = categoryRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CategoryDto>>builder()
                .content(categoryMapper.fromEntityToCategoryDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CategoryDto>> autoComplete(CategoryCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<Category> page = categoryRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CategoryDto>>builder()
                .content(categoryMapper.fromEntityToCategoryDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
