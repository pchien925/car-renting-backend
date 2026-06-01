package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.HandoverReportDto;
import com.base.dto.ResponseListDto;
import com.base.model.criteria.HandoverReportCriteria;
import com.base.request.handoverReport.ConfirmHandoverReportRequest;
import com.base.request.handoverReport.CreateHandoverReportRequest;
import com.base.service.HandoverReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/handover-reports")
@RequiredArgsConstructor
public class HandoverReportController extends ABasicController {

    private final HandoverReportService handoverReportService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HAN_C')")
    public ApiResponse<HandoverReportDto> create(@Valid @RequestBody CreateHandoverReportRequest request) {
        return makeSuccessResponse(handoverReportService.create(request), "Create handover report successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HAN_R')")
    public ApiResponse<HandoverReportDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(handoverReportService.getById(id), "Get handover report successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HAN_L')")
    public ApiResponse<ResponseListDto<List<HandoverReportDto>>> list(HandoverReportCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(handoverReportService.list(criteria, pageable), "Get handover reports successfully");
    }

    @PutMapping(value = "/confirm", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HAN_CON_U')")
    public ApiResponse<HandoverReportDto> confirm(@Valid @RequestBody ConfirmHandoverReportRequest request) {
        return makeSuccessResponse(handoverReportService.confirm(request), "Confirm handover report successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HAN_D')")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        handoverReportService.delete(id);
        return makeSuccessResponse(null, "Delete handover report successfully");
    }
}