package com.base.controller;

import com.base.constant.BaseConstant;
import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.setting.SettingDto;
import com.base.model.criteria.SettingCriteria;
import com.base.request.setting.CreateSettingRequest;
import com.base.request.setting.UpdateSettingRequest;
import com.base.service.SettingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/setting")
@RequiredArgsConstructor
public class SettingController extends ABasicController {
    private final SettingService settingService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SET_C')")
    public ApiResponse<SettingDto> create(@Valid @RequestBody CreateSettingRequest request) {
        return makeSuccessResponse(settingService.create(request), "Create setting successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SET_V')")
    public ApiResponse<SettingDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(settingService.getById(id), "Get setting successfully");
    }

    @GetMapping(value = "/get-by-key", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SET_V')")
    public ApiResponse<SettingDto> getByKey(@RequestParam("keyName") String keyName) {
        return makeSuccessResponse(settingService.getByKey(keyName), "Get setting by key successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SET_U')")
    public ApiResponse<SettingDto> update(@Valid @RequestBody UpdateSettingRequest request) {
        return makeSuccessResponse(settingService.update(request), "Update setting successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SET_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        settingService.delete(id);
        return makeSuccessResponse("Delete setting successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SET_L')")
    public ApiResponse<ResponseListDto<List<SettingDto>>> list(SettingCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(settingService.list(criteria, pageable), "Get setting list successfully");
    }

    @GetMapping(value = "/public-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<SettingDto>>> getPublicGeneral(SettingCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(settingService.publicList(criteria, pageable), "Get public general setting list successfully");
    }
}