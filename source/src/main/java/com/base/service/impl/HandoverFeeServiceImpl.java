package com.base.service.impl;

import com.base.dto.HandoverFeeDto;
import com.base.dto.ResponseListDto;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.HandoverFeeMapper;
import com.base.model.HandoverFee;
import com.base.model.criteria.HandoverFeeCriteria;
import com.base.repository.HandoverFeeRepository;
import com.base.service.ABasicService;
import com.base.service.HandoverFeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HandoverFeeServiceImpl extends ABasicService implements HandoverFeeService {

    private final HandoverFeeRepository handoverFeeRepository;
    private final HandoverFeeMapper handoverFeeMapper;

    @Override
    @Transactional(readOnly = true)
    public HandoverFeeDto getById(Long id) {
        HandoverFee fee = handoverFeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Handover fee not found", ErrorCode.HANDOVER_REPORT_ERROR_NOT_FOUND));
        return handoverFeeMapper.fromEntityToDto(fee);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<HandoverFeeDto>> list(HandoverFeeCriteria criteria, Pageable pageable) {
        Page<HandoverFee> page = handoverFeeRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<HandoverFeeDto>>builder()
                .content(handoverFeeMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
