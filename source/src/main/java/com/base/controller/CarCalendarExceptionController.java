package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.carCalendarException.CarCalendarExceptionDto;
import com.base.model.criteria.CarCalendarExceptionCriteria;
import com.base.request.car.CreateCarCalendarExceptionRequest;
import com.base.request.car.UpdateCarCalendarExceptionRequest;
import com.base.service.CarCalendarExceptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car-calendar-exception")
@RequiredArgsConstructor
public class CarCalendarExceptionController extends ABasicController {

    private final CarCalendarExceptionService carCalendarExceptionService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_CAL_C')")
    public ApiResponse<CarCalendarExceptionDto> create(@Valid @RequestBody CreateCarCalendarExceptionRequest request) {
        return makeSuccessResponse(carCalendarExceptionService.create(request), "Create car calendar exception successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_CAL_V')")
    public ApiResponse<CarCalendarExceptionDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carCalendarExceptionService.getById(id), "Get car calendar exception successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_CAL_U')")
    public ApiResponse<CarCalendarExceptionDto> update(@Valid @RequestBody UpdateCarCalendarExceptionRequest request) {
        return makeSuccessResponse(carCalendarExceptionService.update(request), "Update car calendar exception successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_CAL_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        carCalendarExceptionService.delete(id);
        return makeSuccessResponse("Delete car calendar exception successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_CAL_L')")
    public ApiResponse<ResponseListDto<List<CarCalendarExceptionDto>>> list(CarCalendarExceptionCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carCalendarExceptionService.list(criteria, pageable), "Get car calendar exception list successfully");
    }
}

