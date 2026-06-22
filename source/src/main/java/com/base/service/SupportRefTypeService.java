package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.supportRefType.SupportRefTypeDto;
import com.base.model.criteria.SupportRefTypeCriteria;
import com.base.request.supportRefType.CreateSupportRefTypeRequest;
import com.base.request.supportRefType.UpdateSupportRefTypeRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SupportRefTypeService {
    SupportRefTypeDto create(CreateSupportRefTypeRequest request);

    SupportRefTypeDto update(UpdateSupportRefTypeRequest request);

    SupportRefTypeDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<SupportRefTypeDto>> list(SupportRefTypeCriteria criteria, Pageable pageable);

    ResponseListDto<List<SupportRefTypeDto>> autoComplete(SupportRefTypeCriteria criteria);
}