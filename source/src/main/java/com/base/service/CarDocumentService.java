package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.dto.carDocument.CarDocumentDto;
import com.base.dto.carDocument.CarDocumentLogDto;
import com.base.model.criteria.CarDocumentCriteria;
import com.base.model.criteria.CarDocumentLogCriteria;
import com.base.request.car.CreateCarDocumentRequest;
import com.base.request.car.UpdateCarDocumentRequest;
import com.base.request.car.VerifyCarDocumentRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarDocumentService {
    CarDocumentDto create(CreateCarDocumentRequest request);

    CarDocumentDto update(UpdateCarDocumentRequest request);

    CarDocumentDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarDocumentDto>> list(CarDocumentCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarDto>> listCarsUnverified(Pageable pageable);

    CarDocumentDto verify(VerifyCarDocumentRequest request);

    ResponseListDto<List<CarDocumentLogDto>> listLogs(CarDocumentLogCriteria criteria, Pageable pageable);
}

