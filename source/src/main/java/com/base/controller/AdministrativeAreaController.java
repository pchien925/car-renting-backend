package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.administrativeArea.AdministrativeAreaDto;
import com.base.model.criteria.AdministrativeAreaCriteria;
import com.base.request.administrativeArea.CreateAdministrativeAreaRequest;
import com.base.request.administrativeArea.GetOrCreateAdministrativeAreaRequest;
import com.base.request.administrativeArea.UpdateAdministrativeAreaRequest;
import com.base.service.AdministrativeAreaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/administrative-area")
@RequiredArgsConstructor
public class AdministrativeAreaController extends ABasicController {
    private final AdministrativeAreaService administrativeAreaService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('AD_AREA_C')")
    public ApiResponse<AdministrativeAreaDto> create(@Valid @RequestBody CreateAdministrativeAreaRequest request) {
        return makeSuccessResponse(administrativeAreaService.create(request), "Create administrative area successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('AD_AREA_V')")
    public ApiResponse<AdministrativeAreaDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(administrativeAreaService.getById(id), "Get administrative area successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('AD_AREA_U')")
    public ApiResponse<AdministrativeAreaDto> update(@Valid @RequestBody UpdateAdministrativeAreaRequest request) {
        return makeSuccessResponse(administrativeAreaService.update(request), "Update administrative area successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('AD_AREA_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        administrativeAreaService.delete(id);
        return makeSuccessResponse("Delete administrative area successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('AD_AREA_L')")
    public ApiResponse<ResponseListDto<List<AdministrativeAreaDto>>> list(AdministrativeAreaCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(administrativeAreaService.list(criteria, pageable), "Get administrative area list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<AdministrativeAreaDto>>> autoComplete(AdministrativeAreaCriteria criteria) {
        ResponseListDto<List<AdministrativeAreaDto>> listDto = administrativeAreaService.autoComplete(criteria);
        return makeSuccessResponse(listDto, "Get list administrative area successfully");
    }

    @PostMapping(value = "/get-or-create", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<AdministrativeAreaDto> getOrCreate(@Valid @RequestBody GetOrCreateAdministrativeAreaRequest request) {
        return makeSuccessResponse(administrativeAreaService.getOrCreate(request), "Get or create administrative area successfully");
    }
}