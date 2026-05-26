package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.carCalendarException.CarCalendarExceptionDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarCalendarExceptionMapper;
import com.base.model.Car;
import com.base.model.CarCalendarException;
import com.base.model.criteria.CarCalendarExceptionCriteria;
import com.base.repository.BookingRepository;
import com.base.repository.CarCalendarExceptionRepository;
import com.base.repository.CarRepository;
import com.base.request.car.CreateCarCalendarExceptionRequest;
import com.base.request.car.UpdateCarCalendarExceptionRequest;
import com.base.service.ABasicService;
import com.base.service.CarCalendarExceptionService;
import com.base.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

import static com.base.constant.BaseConstant.BOOKING_STATE_CANCELLED;

@Service
@RequiredArgsConstructor
public class CarCalendarExceptionServiceImpl extends ABasicService implements CarCalendarExceptionService {

    private final CarCalendarExceptionRepository carCalendarExceptionRepository;
    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final CarCalendarExceptionMapper carCalendarExceptionMapper;

    @Override
    @Transactional
    public CarCalendarExceptionDto create(CreateCarCalendarExceptionRequest request) {
        Date startDate = DateUtils.normalizeToStartOfDayUTC(request.getStartDate());
        Date endDate   = DateUtils.normalizeToStartOfDayUTC(request.getEndDate());

        validateDateRange(startDate, endDate);

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        if (carCalendarExceptionRepository.existsOverlap(car.getId(), startDate, endDate)) {
            throw new BadRequestException("Car calendar exception overlaps with an existing schedule",
                    ErrorCode.CAR_CALENDAR_EXCEPTION_ERROR_TIME_CONFLICT);
        }

        if (bookingRepository.existsBookingOverlapExceptCancelled(car.getId(), startDate, endDate, BOOKING_STATE_CANCELLED)) {
            throw new BadRequestException("Cannot set calendar exception because there is an active/pending booking in this period.",
                    ErrorCode.BOOKING_ERROR_DATE_INVALID);
        }

        CarCalendarException entity = carCalendarExceptionMapper.fromCreateRequestToEntity(request);
        entity.setStartDate(startDate);
        entity.setEndDate(endDate);
        entity.setCar(car);
        entity.setStatus(BaseConstant.STATUS_ACTIVE);

        return carCalendarExceptionMapper.fromEntityToDto(carCalendarExceptionRepository.save(entity));
    }

    @Override
    @Transactional
    public CarCalendarExceptionDto update(UpdateCarCalendarExceptionRequest request) {
        CarCalendarException entity = carCalendarExceptionRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car calendar exception not found",
                        ErrorCode.CAR_CALENDAR_EXCEPTION_NOT_FOUND));

        Date startDate = DateUtils.normalizeToStartOfDayUTC(request.getStartDate());
        Date endDate   = DateUtils.normalizeToStartOfDayUTC(request.getEndDate());

        validateDateRange(startDate, endDate);

        if (entity.getCar() != null) {
            if (carCalendarExceptionRepository.existsOverlapExceptId(
                    entity.getCar().getId(), startDate, endDate, entity.getId())) {
                throw new BadRequestException("Car calendar exception overlaps with an existing schedule",
                        ErrorCode.CAR_CALENDAR_EXCEPTION_ERROR_TIME_CONFLICT);
            }

            if (bookingRepository.existsBookingOverlapExceptCancelled(entity.getCar().getId(), startDate, endDate, BOOKING_STATE_CANCELLED)) {
                throw new BadRequestException("Cannot update calendar exception because there is an active/pending booking in this period.",
                        ErrorCode.BOOKING_ERROR_DATE_INVALID);
            }
        }

        carCalendarExceptionMapper.fromUpdateRequestToEntity(request, entity);
        entity.setStartDate(startDate);
        entity.setEndDate(endDate);
        entity.setStatus(BaseConstant.STATUS_ACTIVE);

        return carCalendarExceptionMapper.fromEntityToDto(carCalendarExceptionRepository.save(entity));
    }

    @Override
    public CarCalendarExceptionDto getById(Long id) {
        return carCalendarExceptionRepository.findById(id)
                .map(carCalendarExceptionMapper::fromEntityToDto)
                .orElseThrow(() -> new NotFoundException("Car calendar exception not found", ErrorCode.CAR_CALENDAR_EXCEPTION_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CarCalendarException entity = carCalendarExceptionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car calendar exception not found", ErrorCode.CAR_CALENDAR_EXCEPTION_NOT_FOUND));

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

    private void validateDateRange(Date startDate, Date endDate) {
        Date today = DateUtils.todayUTC();
        if (startDate.before(today)) {
            throw new BadRequestException("Start date cannot be in the past",
                    ErrorCode.BOOKING_ERROR_DATE_INVALID);
        }
        if (startDate.after(endDate)) {
            throw new BadRequestException("Start date must be before or equal to end date",
                    ErrorCode.BOOKING_ERROR_DATE_INVALID);
        }
    }
}


