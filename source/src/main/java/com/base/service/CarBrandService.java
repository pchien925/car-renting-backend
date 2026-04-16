package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.car.CarBrandDto;
import com.base.model.criteria.CarBrandCriteria;
import com.base.request.car.CarBrandCreateRequest;
import com.base.request.car.UpdateCarBrandRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarBrandService {
    CarBrandDto createCarBrand(CarBrandCreateRequest request);

    CarBrandDto update(UpdateCarBrandRequest request);

    CarBrandDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarBrandDto>> list(CarBrandCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarBrandDto>> autoComplete(CarBrandCriteria criteria);
}
