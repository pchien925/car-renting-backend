package com.base.service;

import com.base.dto.HandoverFeeDto;
import com.base.dto.ResponseListDto;
import com.base.model.criteria.HandoverFeeCriteria;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface HandoverFeeService {

    HandoverFeeDto getById(Long id);

    ResponseListDto<List<HandoverFeeDto>> list(HandoverFeeCriteria criteria, Pageable pageable);
}
