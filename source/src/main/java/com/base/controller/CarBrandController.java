package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.carBrand.CarBrandDto;
import com.base.model.criteria.CarBrandCriteria;
import com.base.request.car.CreateCarBrandRequest;
import com.base.request.car.UpdateCarBrandRequest;
import com.base.service.CarBrandService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car-brand")
@RequiredArgsConstructor
public class CarBrandController extends ABasicController {

    private final CarBrandService carBrandService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_BRA_C')")
    public ApiResponse<CarBrandDto> create(@Valid @RequestBody CreateCarBrandRequest request) {
        return makeSuccessResponse(carBrandService.createCarBrand(request), "Create car brand successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_BRA_V')")
    public ApiResponse<CarBrandDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carBrandService.getById(id), "Get car brand successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_BRA_U')")
    public ApiResponse<CarBrandDto> update(@Valid @RequestBody UpdateCarBrandRequest request) {
        return makeSuccessResponse(carBrandService.update(request), "Update car brand successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_BRA_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        carBrandService.delete(id);
        return makeSuccessResponse("Delete car brand successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_BRA_L')")
    public ApiResponse<ResponseListDto<List<CarBrandDto>>> list(CarBrandCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carBrandService.list(criteria, pageable), "Get car brand list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarBrandDto>>> autoComplete(CarBrandCriteria criteria) {
        return makeSuccessResponse(carBrandService.autoComplete(criteria), "Get car brand auto-complete successfully");
    }

    @GetMapping(value = "/public-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarBrandDto>>> publicList(CarBrandCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carBrandService.publicList(criteria, pageable), "Get public car brand list successfully");
    }
}
