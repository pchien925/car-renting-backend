package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.supportRefTypeCategory.SupportRefTypeCategoryDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.SupportRefTypeCategoryMapper;
import com.base.model.Category;
import com.base.model.SupportRefType;
import com.base.model.SupportRefTypeCategory;
import com.base.repository.CategoryRepository;
import com.base.repository.SupportRefTypeCategoryRepository;
import com.base.repository.SupportRefTypeRepository;
import com.base.request.supportRefTypeCategory.CreateSupportRefTypeCategoryRequest;
import com.base.service.ABasicService;
import com.base.service.SupportRefTypeCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SupportRefTypeCategoryServiceImpl extends ABasicService implements SupportRefTypeCategoryService {
    private final SupportRefTypeCategoryRepository supportRefTypeCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final SupportRefTypeRepository supportRefTypeRepository;
    private final SupportRefTypeCategoryMapper supportRefTypeCategoryMapper;

    @Override
    @Transactional
    public SupportRefTypeCategoryDto create(CreateSupportRefTypeCategoryRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));

        if (!BaseConstant.CATEGORY_KIND_SUPPORT_TICKET.equals(category.getKind())) {
            throw new BadRequestException("Category kind must be SUPPORT_TICKET", ErrorCode.SUPPORT_REF_TYPE_CATEGORY_ERROR_INVALID_CATEGORY_KIND);
        }

        SupportRefType refType = supportRefTypeRepository.findById(request.getRefTypeId())
                .orElseThrow(() -> new NotFoundException("Support ref type not found", ErrorCode.SUPPORT_REF_TYPE_ERROR_NOT_FOUND));

        boolean exists = supportRefTypeCategoryRepository.existsByCategoryIdAndRefTypeId(request.getCategoryId(), request.getRefTypeId());
        if (exists) {
            throw new BadRequestException("Support ref type category already exists", ErrorCode.SUPPORT_REF_TYPE_CATEGORY_ERROR_ALREADY_EXIST);
        }

        SupportRefTypeCategory supportRefTypeCategory = new SupportRefTypeCategory();
        supportRefTypeCategory.setCategory(category);
        supportRefTypeCategory.setRefType(refType);

        return supportRefTypeCategoryMapper.fromEntityToSupportRefTypeCategoryDto(
                supportRefTypeCategoryRepository.save(supportRefTypeCategory));
    }

    @Override
    @Transactional
    public void deleteByCategoryIdAndRefTypeId(Long categoryId, Long refTypeId) {
        int deletedRows = supportRefTypeCategoryRepository.deleteByCategoryIdAndRefTypeId(categoryId, refTypeId);

        if (deletedRows == 0) {
            throw new NotFoundException("Support ref type category not found for given IDs",
                    ErrorCode.SUPPORT_REF_TYPE_CATEGORY_ERROR_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SupportRefTypeCategory supportRefTypeCategory = supportRefTypeCategoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Support ref type category not found", ErrorCode.SUPPORT_REF_TYPE_CATEGORY_ERROR_NOT_FOUND));

        supportRefTypeCategoryRepository.delete(supportRefTypeCategory);
    }
}