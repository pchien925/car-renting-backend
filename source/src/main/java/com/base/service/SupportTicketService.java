package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.supportTicket.SupportTicketDto;
import com.base.model.criteria.SupportTicketCriteria;
import com.base.request.supportTicket.AssignSupportTicketRequest;
import com.base.request.supportTicket.CreateSupportTicketRequest;
import com.base.request.supportTicket.UpdateSupportTicketRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SupportTicketService {
    SupportTicketDto create(CreateSupportTicketRequest request);

    SupportTicketDto update(UpdateSupportTicketRequest request);

    SupportTicketDto assign(AssignSupportTicketRequest request);

    SupportTicketDto close(Long id);

    SupportTicketDto getById(Long id);

    ResponseListDto<List<SupportTicketDto>> list(SupportTicketCriteria criteria, Pageable pageable);

    ResponseListDto<List<SupportTicketDto>> myList(SupportTicketCriteria criteria, Pageable pageable);

    void delete(Long id);
}