package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.supportTicket.SupportTicketDto;
import com.base.model.criteria.SupportTicketCriteria;
import com.base.request.supportTicket.AssignSupportTicketRequest;
import com.base.request.supportTicket.CreateSupportTicketRequest;
import com.base.request.supportTicket.TicketIdRequest;
import com.base.request.supportTicket.UpdateSupportTicketRequest;
import com.base.service.SupportTicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/support-tickets")
@RequiredArgsConstructor
public class SupportTicketController extends ABasicController {

    private final SupportTicketService supportTicketService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ST_C')")
    public ApiResponse<SupportTicketDto> create(@Valid @RequestBody CreateSupportTicketRequest request) {
        return makeSuccessResponse(supportTicketService.create(request), "Create support ticket successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ST_U')")
    public ApiResponse<SupportTicketDto> update(@Valid @RequestBody UpdateSupportTicketRequest request) {
        return makeSuccessResponse(supportTicketService.update(request), "Update support ticket successfully");
    }

    @PutMapping(value = "/assign", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ST_AS')")
    public ApiResponse<SupportTicketDto> assign(@Valid @RequestBody AssignSupportTicketRequest request) {
        return makeSuccessResponse(supportTicketService.assign(request), "Assign support ticket successfully");
    }

    @PutMapping(value = "/close", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ST_CL')")
    public ApiResponse<SupportTicketDto> close(@Valid @RequestBody TicketIdRequest request) {
        return makeSuccessResponse(supportTicketService.close(request.getId()), "Close support ticket successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ST_V')")
    public ApiResponse<SupportTicketDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(supportTicketService.getById(id), "Get support ticket successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ST_L')")
    public ApiResponse<ResponseListDto<List<SupportTicketDto>>> list(SupportTicketCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(supportTicketService.list(criteria, pageable), "Get support ticket list successfully");
    }

    @GetMapping(value = "/my-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<SupportTicketDto>>> myList(SupportTicketCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(supportTicketService.myList(criteria, pageable), "Get my support ticket list successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ST_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        supportTicketService.delete(id);
        return makeSuccessResponse("Delete support ticket successfully");
    }
}