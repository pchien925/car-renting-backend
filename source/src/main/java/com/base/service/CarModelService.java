package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.carModel.CarModelDto;
import com.base.model.criteria.CarModelCriteria;
import com.base.request.car.CreateCarModelRequest;
import com.base.request.car.UpdateCarModelRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarModelService {
    CarModelDto create(CreateCarModelRequest request);

    CarModelDto update(UpdateCarModelRequest request);

    CarModelDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarModelDto>> list(CarModelCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarModelDto>> autoComplete(CarModelCriteria criteria);

    ResponseListDto<List<CarModelDto>> publicList(CarModelCriteria criteria, Pageable pageable);
}
