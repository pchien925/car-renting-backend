package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.model.criteria.CarCriteria;
import com.base.request.car.CarCreateRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarService {
    void createCar(CarCreateRequest request);

    CarDto getById(Long id);

    ResponseListDto<List<CarDto>> list(CarCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarDto>> autoComplete(CarCriteria criteria);
}
