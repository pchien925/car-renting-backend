package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.carPricing.CarPricingDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarPricingMapper;
import com.base.model.Car;
import com.base.model.CarPricing;
import com.base.model.criteria.CarPricingCriteria;
import com.base.repository.CarPricingRepository;
import com.base.repository.CarRepository;
import com.base.request.car.CreateCarPricingRequest;
import com.base.request.car.UpdateCarPricingRequest;
import com.base.service.ABasicService;
import com.base.service.CarPricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CarPricingServiceImpl extends ABasicService implements CarPricingService {

    private final CarPricingRepository carPricingRepository;
    private final CarRepository carRepository;
    private final CarPricingMapper carPricingMapper;

    @Override
    @Transactional
    public CarPricingDto create(CreateCarPricingRequest request) {
        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        // If new pricing is default, unset existing default pricing for this car
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            carPricingRepository.findByCarIdAndIsDefaultTrue(request.getCarId())
                    .ifPresent(existingPricing -> {
                        existingPricing.setIsDefault(false);
                        carPricingRepository.save(existingPricing);
                    });
        }

        CarPricing carPricing = carPricingMapper.fromCreateApiRequestToEntity(request);
        carPricing.setCar(car);

        return carPricingMapper.fromEntityToDto(carPricingRepository.save(carPricing));
    }

    @Override
    @Transactional
    public CarPricingDto update(UpdateCarPricingRequest request) {
        CarPricing carPricing = carPricingRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car pricing not found", ErrorCode.CAR_PRICING_NOT_FOUND));

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        // If updating to default, unset other default pricing for this car
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            carPricingRepository.findByCarIdAndIsDefaultTrue(request.getCarId())
                    .ifPresent(existingPricing -> {
                        if (!existingPricing.getId().equals(request.getId())) {
                            existingPricing.setIsDefault(false);
                            carPricingRepository.save(existingPricing);
                        }
                    });
        }

        carPricingMapper.fromUpdateApiRequestToEntity(request, carPricing);
        carPricing.setCar(car);

        return carPricingMapper.fromEntityToDto(carPricingRepository.save(carPricing));
    }

    @Override
    public CarPricingDto getById(Long id) {
        return carPricingRepository.findById(id)
                .map(carPricingMapper::fromEntityToDto)
                .orElseThrow(() -> new NotFoundException("Car pricing not found", ErrorCode.CAR_PRICING_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CarPricing carPricing = carPricingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car pricing not found", ErrorCode.CAR_PRICING_NOT_FOUND));
        if (Boolean.TRUE.equals(carPricing.getIsDefault())) {
            throw new BadRequestException("Cannot delete default car pricing", ErrorCode.CAR_PRICING_CANNOT_DELETE_DEFAULT);
        }
        carPricingRepository.delete(carPricing);
    }

    @Override
    public ResponseListDto<List<CarPricingDto>> list(CarPricingCriteria criteria, Pageable pageable) {
        Page<CarPricing> page = carPricingRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarPricingDto>>builder()
                .content(carPricingMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarPricingDto>> autoComplete(CarPricingCriteria criteria) {
        Pageable pageable = PageRequest.of(0, 10);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        Page<CarPricing> page = carPricingRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<CarPricingDto>>builder()
                .content(carPricingMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public CarPricing getPricingByDateRange(Long carId, Date bookingDate) {
        return carPricingRepository.findFirstByCarIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusOrderByIsDefaultAscStartDateDescEndDateDesc(
                        carId,
                        bookingDate,
                        bookingDate,
                        BaseConstant.STATUS_ACTIVE)

                .orElseGet(() -> carPricingRepository.findByCarIdAndIsDefaultTrueAndStatus(carId, BaseConstant.STATUS_ACTIVE)
                        .orElseThrow(() -> new NotFoundException(
                                "Car pricing not found",
                                ErrorCode.CAR_PRICING_NOT_FOUND
                        )));
    }
}

