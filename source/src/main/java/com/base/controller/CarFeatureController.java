package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.carFeature.CarFeatureDto;
import com.base.model.criteria.CarFeatureCriteria;
import com.base.request.car.CreateCarFeatureRequest;
import com.base.request.car.UpdateCarFeatureRequest;
import com.base.service.CarFeatureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car-feature")
@RequiredArgsConstructor
public class CarFeatureController extends ABasicController {

    private final CarFeatureService carFeatureService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_FEA_C')")
    public ApiResponse<CarFeatureDto> create(@Valid @RequestBody CreateCarFeatureRequest request) {
        return makeSuccessResponse(carFeatureService.create(request), "Create car feature successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_FEA_V')")
    public ApiResponse<CarFeatureDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carFeatureService.getById(id), "Get car feature successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_FEA_U')")
    public ApiResponse<CarFeatureDto> update(@Valid @RequestBody UpdateCarFeatureRequest request) {
        return makeSuccessResponse(carFeatureService.update(request), "Update car feature successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_FEA_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        carFeatureService.delete(id);
        return makeSuccessResponse("Delete car feature successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_FEA_L')")
    public ApiResponse<ResponseListDto<List<CarFeatureDto>>> list(CarFeatureCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carFeatureService.list(criteria, pageable), "Get car feature list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarFeatureDto>>> autoComplete(CarFeatureCriteria criteria) {
        return makeSuccessResponse(carFeatureService.autoComplete(criteria), "Get car feature auto-complete successfully");
    }

    @GetMapping(value = "/public-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CarFeatureDto>>> publicList(CarFeatureCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carFeatureService.publicList(criteria, pageable), "Get public car feature list successfully");
    }
}
