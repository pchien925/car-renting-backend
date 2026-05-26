package com.base.service;

import com.base.dto.HandoverReportDto;
import com.base.dto.ResponseListDto;
import com.base.dto.booking.BookingDto;
import com.base.dto.booking.CalculatePriceDto;
import com.base.dto.bookingHistory.BookingHistoryDto;
import com.base.model.criteria.BookingCriteria;
import com.base.model.criteria.BookingHistoryCriteria;
import com.base.model.criteria.HandoverReportCriteria;
import com.base.request.booking.BookingActionRequest;
import com.base.request.booking.CalculatePriceRequest;
import com.base.request.booking.CompleteBookingRequest;
import com.base.request.booking.CreateBookingRequest;
import com.base.request.booking.CreateHandoverReportRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BookingService {
    BookingDto create(CreateBookingRequest request);

    BookingDto getById(Long id);

    ResponseListDto<List<BookingDto>> list(BookingCriteria criteria, Pageable pageable);

    ResponseListDto<List<BookingDto>> myList(BookingCriteria criteria, Pageable pageable);

    ResponseListDto<List<BookingHistoryDto>> histories(BookingHistoryCriteria criteria, Pageable pageable);

    ResponseListDto<List<HandoverReportDto>> listHandoverReports(HandoverReportCriteria criteria, Pageable pageable);

    BookingDto cancel(BookingActionRequest request);

    BookingDto confirm(BookingActionRequest request);

    BookingDto complete(CompleteBookingRequest request);

    BookingDto handover(CreateHandoverReportRequest request);

    BookingDto doReturn(CreateHandoverReportRequest request);

    CalculatePriceDto calculatePrice(CalculatePriceRequest request);
}

