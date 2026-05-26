package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.dto.car.UnavailableDateDto;
import com.base.dto.carVerifyLog.CarVerifyLogDto;
import com.base.model.criteria.CarCriteria;
import com.base.model.criteria.CarVerifyLogCriteria;
import com.base.request.car.CreateCarRequest;
import com.base.request.car.UpdateCarRequest;
import com.base.request.car.VerifyCarRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarService {
    CarDto create(CreateCarRequest request);

    CarDto update(UpdateCarRequest request);

    CarDto verify(VerifyCarRequest request);

    CarDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarDto>> list(CarCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarDto>> publicList(CarCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarDto>> myList(CarCriteria criteria, Pageable pageable);

    ResponseListDto<List<CarDto>> autoComplete(CarCriteria criteria);

    ResponseListDto<List<CarVerifyLogDto>> listLogs(CarVerifyLogCriteria criteria, Pageable pageable);

    List<UnavailableDateDto> getUnavailableDates(Long carId);
}
