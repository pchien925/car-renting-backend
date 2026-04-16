package com.base.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.model.criteria.CarCriteria;
import com.base.request.car.CarCreateRequest;
import com.base.service.CarService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car")
@RequiredArgsConstructor
public class CarController extends ABasicController {

    private final CarService carService;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> create(@Valid @ModelAttribute CarCreateRequest request) {
        carService.createCar(request);
        return makeSuccessResponse("Car created successfully.");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_R')")
    public ApiResponse<CarDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carService.getById(id), "Get car successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_L')")
    public ApiResponse<ResponseListDto<List<CarDto>>> list(CarCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carService.list(criteria, pageable), "Get car list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_AC')")
    public ApiResponse<ResponseListDto<List<CarDto>>> autoComplete(CarCriteria criteria) {
        return makeSuccessResponse(carService.autoComplete(criteria), "Get car auto-complete successfully");
    }
}


