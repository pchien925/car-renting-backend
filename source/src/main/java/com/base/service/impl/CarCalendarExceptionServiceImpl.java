package com.base.service.impl;

import com.base.dto.ResponseListDto;
import com.base.dto.carCalendarException.CarCalendarExceptionDto;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarCalendarExceptionMapper;
import com.base.model.Car;
import com.base.model.CarCalendarException;
import com.base.model.criteria.CarCalendarExceptionCriteria;
import com.base.repository.CarCalendarExceptionRepository;
import com.base.repository.CarRepository;
import com.base.request.car.CreateCarCalendarExceptionRequest;
import com.base.request.car.UpdateCarCalendarExceptionRequest;
import com.base.service.ABasicService;
import com.base.service.CarCalendarExceptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarCalendarExceptionServiceImpl extends ABasicService implements CarCalendarExceptionService {

    private final CarCalendarExceptionRepository carCalendarExceptionRepository;
    private final CarRepository carRepository;
    private final CarCalendarExceptionMapper carCalendarExceptionMapper;

    @Override
    @Transactional
    public CarCalendarExceptionDto create(CreateCarCalendarExceptionRequest request) {
        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        CarCalendarException entity = carCalendarExceptionMapper.fromCreateRequestToEntity(request);
        entity.setCar(car);

        return carCalendarExceptionMapper.fromEntityToDto(carCalendarExceptionRepository.save(entity));
    }

    @Override
    @Transactional
    public CarCalendarExceptionDto update(UpdateCarCalendarExceptionRequest request) {
        CarCalendarException entity = carCalendarExceptionRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car calendar exception not found", ErrorCode.ERROR_NOT_FOUND));

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        carCalendarExceptionMapper.fromUpdateRequestToEntity(request, entity);
        entity.setCar(car);

        return carCalendarExceptionMapper.fromEntityToDto(carCalendarExceptionRepository.save(entity));
    }

    @Override
    public CarCalendarExceptionDto getById(Long id) {
        return carCalendarExceptionRepository.findById(id)
                .map(carCalendarExceptionMapper::fromEntityToDto)
                .orElseThrow(() -> new NotFoundException("Car calendar exception not found", ErrorCode.ERROR_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CarCalendarException entity = carCalendarExceptionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car calendar exception not found", ErrorCode.ERROR_NOT_FOUND));

        carCalendarExceptionRepository.delete(entity);
    }

    @Override
    public ResponseListDto<List<CarCalendarExceptionDto>> list(CarCalendarExceptionCriteria criteria, Pageable pageable) {
        Page<CarCalendarException> page = carCalendarExceptionRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarCalendarExceptionDto>>builder()
                .content(carCalendarExceptionMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}


