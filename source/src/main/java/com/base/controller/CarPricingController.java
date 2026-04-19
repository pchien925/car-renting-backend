package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.carPricing.CarPricingDto;
import com.base.model.criteria.CarPricingCriteria;
import com.base.request.car.CreateCarPricingRequest;
import com.base.request.car.UpdateCarPricingRequest;
import com.base.service.CarPricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car-pricing")
@RequiredArgsConstructor
public class CarPricingController extends ABasicController {

    private final CarPricingService carPricingService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_PRI_C')")
    public ApiResponse<CarPricingDto> create(@Valid @RequestBody CreateCarPricingRequest request) {
        return makeSuccessResponse(carPricingService.create(request), "Create car pricing successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_PRI_V')")
    public ApiResponse<CarPricingDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carPricingService.getById(id), "Get car pricing successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_PRI_U')")
    public ApiResponse<CarPricingDto> update(@Valid @RequestBody UpdateCarPricingRequest request) {
        return makeSuccessResponse(carPricingService.update(request), "Update car pricing successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_PRI_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        carPricingService.delete(id);
        return makeSuccessResponse("Delete car pricing successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_PRI_L')")
    public ApiResponse<ResponseListDto<List<CarPricingDto>>> list(CarPricingCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carPricingService.list(criteria, pageable), "Get car pricing list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_PRI_AC')")
    public ApiResponse<ResponseListDto<List<CarPricingDto>>> autoComplete(CarPricingCriteria criteria) {
        return makeSuccessResponse(carPricingService.autoComplete(criteria), "Get car pricing auto-complete successfully");
    }
}
