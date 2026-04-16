package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.dto.carDocument.CarDocumentDto;
import com.base.dto.carDocument.CarDocumentLogDto;
import com.base.model.criteria.CarDocumentCriteria;
import com.base.model.criteria.CarDocumentLogCriteria;
import com.base.request.car.CreateCarDocumentRequest;
import com.base.request.car.UpdateCarDocumentRequest;
import com.base.request.car.VerifyCarDocumentRequest;
import com.base.service.CarDocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/car-document")
@RequiredArgsConstructor
public class CarDocumentController extends ABasicController {

    private final CarDocumentService carDocumentService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_C')")
    public ApiResponse<CarDocumentDto> create(@Valid @RequestBody CreateCarDocumentRequest request) {
        return makeSuccessResponse(carDocumentService.create(request), "Create car document successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_V')")
    public ApiResponse<CarDocumentDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(carDocumentService.getById(id), "Get car document successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_U')")
    public ApiResponse<CarDocumentDto> update(@Valid @RequestBody UpdateCarDocumentRequest request) {
        return makeSuccessResponse(carDocumentService.update(request), "Update car document successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        carDocumentService.delete(id);
        return makeSuccessResponse("Delete car document successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_L')")
    public ApiResponse<ResponseListDto<List<CarDocumentDto>>> list(CarDocumentCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carDocumentService.list(criteria, pageable), "Get car document list successfully");
    }

    @GetMapping(value = "/unverified-cars", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_UV')")
    public ApiResponse<ResponseListDto<List<CarDto>>> listCarsUnverified(Pageable pageable) {
        return makeSuccessResponse(carDocumentService.listCarsUnverified(pageable), "Get cars with unverified documents successfully");
    }

    @PutMapping(value = "/verify", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_VE')")
    public ApiResponse<CarDocumentDto> verify(@Valid @RequestBody VerifyCarDocumentRequest request) {
        return makeSuccessResponse(carDocumentService.verify(request), "Verify car document successfully");
    }

    @GetMapping(value = "/logs", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAR_DOC_LOG_L')")
    public ApiResponse<ResponseListDto<List<CarDocumentLogDto>>> listLogs(CarDocumentLogCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(carDocumentService.listLogs(criteria, pageable), "Get car document logs successfully");
    }
}

