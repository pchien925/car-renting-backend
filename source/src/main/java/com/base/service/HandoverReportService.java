package com.base.service;

import com.base.dto.HandoverReportDto;
import com.base.dto.ResponseListDto;
import com.base.model.criteria.HandoverReportCriteria;
import com.base.request.handoverReport.ConfirmHandoverReportRequest;
import com.base.request.handoverReport.CreateHandoverReportRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface HandoverReportService {
    HandoverReportDto create(CreateHandoverReportRequest request);

    HandoverReportDto getById(Long id);

    ResponseListDto<List<HandoverReportDto>> list(HandoverReportCriteria criteria, Pageable pageable);

    HandoverReportDto confirm(ConfirmHandoverReportRequest request);

    void delete(Long id);
}