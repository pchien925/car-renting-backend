package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.location.LocationDto;
import com.base.model.criteria.LocationCriteria;
import com.base.request.location.CreateLocationRequest;
import com.base.request.location.UpdateLocationRequest;
import com.base.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/location")
@RequiredArgsConstructor
public class LocationController extends ABasicController {
    private final LocationService locationService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('LOC_C')")
    public ApiResponse<LocationDto> create(@Valid @RequestBody CreateLocationRequest request) {
        return makeSuccessResponse(locationService.create(request), "Create location successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('LOC_V')")
    public ApiResponse<LocationDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(locationService.getById(id), "Get location successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('LOC_U')")
    public ApiResponse<LocationDto> update(@Valid @RequestBody UpdateLocationRequest request) {
        return makeSuccessResponse(locationService.update(request), "Update location successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('LOC_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        locationService.delete(id);
        return makeSuccessResponse("Delete location successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('LOC_L')")
    public ApiResponse<ResponseListDto<List<LocationDto>>> list(LocationCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(locationService.list(criteria, pageable), "Get location list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<LocationDto>>> autoComplete(LocationCriteria criteria) {
        ResponseListDto<List<LocationDto>> listDto = locationService.autoComplete(criteria);
        return makeSuccessResponse(listDto, "Get list location successfully");
    }
}