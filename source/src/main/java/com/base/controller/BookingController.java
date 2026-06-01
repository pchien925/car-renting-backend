package com.base.controller;

import com.base.dto.ApiResponse;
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
import com.base.request.handoverReport.CreateHandoverReportRequest;
import com.base.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/booking")
@RequiredArgsConstructor
public class BookingController extends ABasicController {

    private final BookingService bookingService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_C')")
    public ApiResponse<BookingDto> create(@Valid @RequestBody CreateBookingRequest request) {
        return makeSuccessResponse(bookingService.create(request), "Create booking successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_R')")
    public ApiResponse<BookingDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(bookingService.getById(id), "Get booking successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_L')")
    public ApiResponse<ResponseListDto<List<BookingDto>>> list(BookingCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(bookingService.list(criteria, pageable), "Get booking list successfully");
    }

    @GetMapping(value = "/my-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<BookingDto>>> myList(BookingCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(bookingService.myList(criteria, pageable), "Get my booking list successfully");
    }

    @GetMapping(value = "/histories", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_HIS_L')")
    public ApiResponse<ResponseListDto<List<BookingHistoryDto>>> histories(BookingHistoryCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(bookingService.histories(criteria, pageable), "Get booking histories successfully");
    }

    @GetMapping(value = "/handover-reports", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_HAN_R')")
    public ApiResponse<ResponseListDto<List<HandoverReportDto>>> listHandoverReports(
            HandoverReportCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(bookingService.listHandoverReports(criteria, pageable), 
                "Get handover reports successfully");
    }

    @PutMapping(value = "/cancel", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_CAN_U')")
    public ApiResponse<BookingDto> cancel(@Valid @RequestBody BookingActionRequest request) {
        return makeSuccessResponse(bookingService.cancel(request), "Cancel booking successfully");
    }

    @PutMapping(value = "/confirm", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_CON_U')")
    public ApiResponse<BookingDto> confirm(@Valid @RequestBody BookingActionRequest request) {
        return makeSuccessResponse(bookingService.confirm(request), "Confirm booking successfully");
    }

    @PutMapping(value = "/complete", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_COM_U')")
    public ApiResponse<BookingDto> complete(@Valid @RequestBody CompleteBookingRequest request) {
        return makeSuccessResponse(bookingService.complete(request), "Complete booking successfully");
    }

    @PostMapping(value = "/handover", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_HAN_U')")
    public ApiResponse<BookingDto> handover(@Valid @RequestBody CreateHandoverReportRequest request) {
        return makeSuccessResponse(bookingService.handover(request), "Handover booking successfully");
    }

    @PostMapping(value = "/return", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('BOOK_RET_U')")
    public ApiResponse<BookingDto> doReturn(@Valid @RequestBody CreateHandoverReportRequest request) {
        return makeSuccessResponse(bookingService.doReturn(request), "Return booking successfully");
    }

    @PostMapping(value = "/calculate-price", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<CalculatePriceDto> calculatePrice(@Valid @RequestBody CalculatePriceRequest request) {
        return makeSuccessResponse(bookingService.calculatePrice(request), "Calculate price successfully");
    }
}

