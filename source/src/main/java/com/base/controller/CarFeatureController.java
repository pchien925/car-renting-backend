package com.base.controller;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.base.dto.ApiResponse;
import com.base.dto.car.CarBrandDto;
import com.base.request.car.CarFeatureCreateRequest;
import com.base.service.CarBrandService;
import com.base.service.CarFeatureService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/car-features")
@RequiredArgsConstructor
@Slf4j
public class CarFeatureController extends ABasicController {

    private final CarFeatureService carFeatureService;
    
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> create(@Valid @ModelAttribute CarFeatureCreateRequest request) {
        carFeatureService.createCarFeature(request);
        return makeSuccessResponse("Car feature created successfully");
    }

}
