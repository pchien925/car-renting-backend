package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.carDocument.CarDocumentDto;
import com.base.model.criteria.CarDocumentCriteria;
import com.base.request.car.CreateCarDocumentRequest;
import com.base.request.car.UpdateCarDocumentRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarDocumentService {
    CarDocumentDto create(CreateCarDocumentRequest request);

    CarDocumentDto update(UpdateCarDocumentRequest request);

    CarDocumentDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarDocumentDto>> list(CarDocumentCriteria criteria, Pageable pageable);
}

