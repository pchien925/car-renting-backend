package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.carPricing.CarPricingDto;
import com.base.model.CarPricing;
import com.base.model.criteria.CarPricingCriteria;
import com.base.request.car.CreateCarPricingRequest;
import com.base.request.car.UpdateCarPricingRequest;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

public interface CarPricingService {
    CarPricingDto create(CreateCarPricingRequest request);

    CarPricingDto update(UpdateCarPricingRequest request);

    CarPricingDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarPricingDto>> list(CarPricingCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarPricingDto>> autoComplete(CarPricingCriteria criteria);

    CarPricing getPricingByDateRange(Long carId, Date bookingDate);
}
