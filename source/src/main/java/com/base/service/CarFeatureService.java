package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.carFeature.CarFeatureDto;
import com.base.model.criteria.CarFeatureCriteria;
import com.base.request.car.CreateCarFeatureRequest;
import com.base.request.car.UpdateCarFeatureRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarFeatureService {
    CarFeatureDto create(CreateCarFeatureRequest request);

    CarFeatureDto update(UpdateCarFeatureRequest request);

    CarFeatureDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarFeatureDto>> list(CarFeatureCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarFeatureDto>> autoComplete(CarFeatureCriteria criteria);

    ResponseListDto<List<CarFeatureDto>> publicList(CarFeatureCriteria criteria, Pageable pageable);
}
