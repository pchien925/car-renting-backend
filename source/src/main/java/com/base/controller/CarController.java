package com.base.controller;

import com.base.request.car.CreateCarRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.dto.car.UnavailableDateDto;
import com.base.dto.carVerifyLog.CarVerifyLogDto;
import com.base.model.criteria.CarCriteria;
import com.base.model.criteria.CarVerifyLogCriteria;
import com.base.request.car.UpdateCarRequest;
import com.base.request.car.VerifyCarRequest;
import com.base.service.CarService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car")
@RequiredArgsConstructor
public class CarController extends ABasicController {

    private final CarService carService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_C')")
    public ApiResponse<CarDto> create(@Valid @RequestBody CreateCarRequest request) {
        return makeSuccessResponse(carService.create(request), "Create car successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_U')")
    public ApiResponse<CarDto> update(@Valid @RequestBody UpdateCarRequest request) {
        return makeSuccessResponse(carService.update(request), "Update car successfully");
    }

    @PutMapping(value = "/verify", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_VE')")
    public ApiResponse<CarDto> verify(@Valid @RequestBody VerifyCarRequest request) {
        return makeSuccessResponse(carService.verify(request), "Verify car successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        carService.delete(id);
        return makeSuccessResponse("Delete car successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
//    @PreAuthorize("hasRole('CAR_V')")
    public ApiResponse<CarDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carService.getById(id), "Get car successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_L')")
    public ApiResponse<ResponseListDto<List<CarDto>>> list(CarCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carService.list(criteria, pageable), "Get car list successfully");
    }

    @GetMapping(value = "/public-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarDto>>> publicList(CarCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carService.publicList(criteria, pageable), "Get public car list successfully");
    }

    @GetMapping(value = "/my-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarDto>>> myList(CarCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carService.myList(criteria, pageable), "Get my car list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarDto>>> autoComplete(CarCriteria criteria) {
        return makeSuccessResponse(carService.autoComplete(criteria), "Get car auto-complete successfully");
    }

    @GetMapping(value = "/logs", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_LOG_L')")
    public ApiResponse<ResponseListDto<List<CarVerifyLogDto>>> listLogs(CarVerifyLogCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carService.listLogs(criteria, pageable), "Get car verify logs successfully");
    }

    @GetMapping(value = "/{id}/unavailable-dates", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<List<UnavailableDateDto>> getUnavailableDates(@PathVariable("id") Long id) {
        return makeSuccessResponse(carService.getUnavailableDates(id), "Get unavailable dates successfully");
    }
}


