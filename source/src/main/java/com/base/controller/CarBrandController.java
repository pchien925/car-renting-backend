package com.base.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.base.dto.ApiResponse;
import com.base.dto.car.CarBrandDto;
import com.base.request.car.CarModelCreateRequest;
import com.base.service.CarBrandService;
import com.base.service.CarModelService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/car-brands")
@RequiredArgsConstructor
@Slf4j
public class CarBrandController extends ABasicController {

    private final CarBrandService carBrandService;
    private final CarModelService carModelService;
    
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> create(@Valid CarBrandDto request) {
        carBrandService.createCarBrand(request);
        return makeSuccessResponse("Car brand created successfully.");
    }

    @PostMapping(value = "/{id}/models/create", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> createCarModel(@PathVariable String id, @Valid @RequestBody CarModelCreateRequest request) {
        carModelService.createCarModel(id, request);
        return makeSuccessResponse("Car models created successfully.");
    }

}
