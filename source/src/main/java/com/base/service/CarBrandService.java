package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.carBrand.CarBrandDto;
import com.base.model.criteria.CarBrandCriteria;
import com.base.request.car.CreateCarBrandRequest;
import com.base.request.car.UpdateCarBrandRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarBrandService {
    CarBrandDto createCarBrand(CreateCarBrandRequest request);

    CarBrandDto update(UpdateCarBrandRequest request);

    CarBrandDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarBrandDto>> list(CarBrandCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarBrandDto>> autoComplete(CarBrandCriteria criteria);

    ResponseListDto<List<CarBrandDto>> publicList(CarBrandCriteria criteria, Pageable pageable);
}
