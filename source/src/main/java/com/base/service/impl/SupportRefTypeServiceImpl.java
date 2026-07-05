package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.supportRefType.SupportRefTypeDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.SupportRefTypeMapper;
import com.base.model.SupportRefType;
import com.base.model.criteria.SupportRefTypeCriteria;
import com.base.repository.SupportRefTypeRepository;
import com.base.request.supportRefType.CreateSupportRefTypeRequest;
import com.base.request.supportRefType.UpdateSupportRefTypeRequest;
import com.base.service.ABasicService;
import com.base.service.SupportRefTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupportRefTypeServiceImpl extends ABasicService implements SupportRefTypeService {
    private final SupportRefTypeRepository supportRefTypeRepository;
    private final SupportRefTypeMapper supportRefTypeMapper;

    @Override
    @Transactional
    public SupportRefTypeDto create(CreateSupportRefTypeRequest request) {
        if (supportRefTypeRepository.existsByEntityName(request.getEntityName())) {
            throw new BadRequestException("Entity name already exists", ErrorCode.SUPPORT_REF_TYPE_ERROR_ALREADY_EXIST);
        }

        SupportRefType supportRefType = supportRefTypeMapper.fromCreateRequestToEntity(request);
        return supportRefTypeMapper.fromEntityToSupportRefTypeDto(supportRefTypeRepository.save(supportRefType));
    }

    @Override
    @Transactional
    public SupportRefTypeDto update(UpdateSupportRefTypeRequest request) {
        SupportRefType supportRefType = supportRefTypeRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Support ref type not found", ErrorCode.SUPPORT_REF_TYPE_ERROR_NOT_FOUND));

        supportRefTypeMapper.fromUpdateRequestToEntity(request, supportRefType);
        return supportRefTypeMapper.fromEntityToSupportRefTypeDto(supportRefTypeRepository.save(supportRefType));
    }

    @Override
    public SupportRefTypeDto getById(Long id) {
        return supportRefTypeRepository.findById(id)
                .map(supportRefTypeMapper::fromEntityToSupportRefTypeDto)
                .orElseThrow(() -> new NotFoundException("Support ref type not found", ErrorCode.SUPPORT_REF_TYPE_ERROR_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SupportRefType supportRefType = supportRefTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Support ref type not found", ErrorCode.SUPPORT_REF_TYPE_ERROR_NOT_FOUND));

        supportRefTypeRepository.delete(supportRefType);
    }

    @Override
    public ResponseListDto<List<SupportRefTypeDto>> list(SupportRefTypeCriteria criteria, Pageable pageable) {
        Page<SupportRefType> page = supportRefTypeRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<SupportRefTypeDto>>builder()
                .content(supportRefTypeMapper.fromEntityToSupportRefTypeDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<SupportRefTypeDto>> autoComplete(SupportRefTypeCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<SupportRefType> page = supportRefTypeRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<SupportRefTypeDto>>builder()
                .content(supportRefTypeMapper.fromEntityToSupportRefTypeDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}