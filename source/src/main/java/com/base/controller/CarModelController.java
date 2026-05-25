package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.carModel.CarModelDto;
import com.base.model.criteria.CarModelCriteria;
import com.base.request.car.CreateCarModelRequest;
import com.base.request.car.UpdateCarModelRequest;
import com.base.service.CarModelService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car-model")
@RequiredArgsConstructor
public class CarModelController extends ABasicController {

    private final CarModelService carModelService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_MOD_C')")
    public ApiResponse<CarModelDto> create(@Valid @RequestBody CreateCarModelRequest request) {
        return makeSuccessResponse(carModelService.create(request), "Create car model successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_MOD_V')")
    public ApiResponse<CarModelDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carModelService.getById(id), "Get car model successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_MOD_U')")
    public ApiResponse<CarModelDto> update(@Valid @RequestBody UpdateCarModelRequest request) {
        return makeSuccessResponse(carModelService.update(request), "Update car model successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_MOD_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        carModelService.delete(id);
        return makeSuccessResponse("Delete car model successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_MOD_L')")
    public ApiResponse<ResponseListDto<List<CarModelDto>>> list(CarModelCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carModelService.list(criteria, pageable), "Get car model list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarModelDto>>> autoComplete(CarModelCriteria criteria) {
        return makeSuccessResponse(carModelService.autoComplete(criteria), "Get car model auto-complete successfully");
    }

    @GetMapping(value = "/public-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarModelDto>>> publicList(CarModelCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carModelService.publicList(criteria, pageable), "Get public car model list successfully");
    }
}
