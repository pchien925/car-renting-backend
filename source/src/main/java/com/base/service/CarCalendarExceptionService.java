package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.carCalendarException.CarCalendarExceptionDto;
import com.base.model.criteria.CarCalendarExceptionCriteria;
import com.base.request.car.CreateCarCalendarExceptionRequest;
import com.base.request.car.UpdateCarCalendarExceptionRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CarCalendarExceptionService {
    CarCalendarExceptionDto create(CreateCarCalendarExceptionRequest request);

    CarCalendarExceptionDto update(UpdateCarCalendarExceptionRequest request);

    CarCalendarExceptionDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<CarCalendarExceptionDto>> list(CarCalendarExceptionCriteria criteria, Pageable pageable);
}

