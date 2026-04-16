package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.mapper.CarMapper;
import com.base.model.criteria.CarCriteria;
import com.base.repository.UserRepository;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import com.base.service.ABasicService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.base.exception.BadRequestException;
import com.base.model.Car;
import com.base.model.CarDocument;
import com.base.model.CarFeature;
import com.base.model.CarImage;
import com.base.model.CarPricing;
import com.base.repository.CarFeatureRepository;
import com.base.repository.CarModelRepository;
import com.base.repository.CarRepository;
import com.base.request.car.CarCreateRequest;
import com.base.service.CarService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarServiceImpl  extends ABasicService implements CarService{
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final CarMapper carMapper;
    private final CarFeatureRepository carFeatureRepository;
    private final CarModelRepository carModelRepository;
    private final UserDetailServiceImpl userDetailServiceImpl;

    @Override
    public void createCar(CarCreateRequest request) {
        //Create Car entity from request
        Car car = Car.builder()
                .plateNumber(request.plateNumber())
                .color(request.color())
                .yearProduced(request.yearProduced())
                .description(request.description())
                .isDriverRent(request.isDriverRent())
                .fuelConsumption(request.fuelConsumption())
                .transmissionType(request.transmission())
                .fuelType(request.fuelType())
                .carPricing(new ArrayList<>())
                .images(new ArrayList<>())
                .carDocuments(new ArrayList<>())
                .features(new HashSet<>())
                .build();

        // Set car owner
        Long accountId = userDetailServiceImpl.getAddInfoFromToken().getAccountId();
        car.setOwner(userRepository.findById(accountId).orElseThrow(() -> new BadRequestException("User not found with id: " + accountId)));

        // Set car model
        if (request.modelId() != null) {
            car.setModel(carModelRepository.findById(request.modelId())
                    .orElseThrow(() -> new BadRequestException("Car model not found with id: " + request.modelId())));
        }

        // Set car prices
        car.getCarPricing().add(
                CarPricing.builder()
                .dailyRate(request.pricing().dailyRate())
                .weekendRate(request.pricing().weekendRate())
                .securityDeposit(request.pricing().securityDeposit())
                .startDate(Date.valueOf(request.pricing().startDate()))
                .car(car)
                .build());

        //Set car features
        if (request.features() != null && !request.features().isEmpty()) {
            for(Long featureId : request.features()) {
                CarFeature feature = carFeatureRepository.findById(featureId)
                        .orElseThrow(() -> new BadRequestException("Feature not found with id: " + featureId));

                car.getFeatures().add(feature);
            }
        }

        //Set car images
        if (request.images() != null && !request.images().isEmpty()) {
            request.images().forEach(imageRequest -> {
                CarImage image = CarImage.builder()
                        .imageUrl(imageRequest.image())
                        .isThumbnail(imageRequest.isThumbnail())
                        .car(car)
                        .build();
                car.getImages().add(image);
            });
        }

        if (request.carDocument() != null) {
            car.getCarDocuments().add(CarDocument.builder()
                    .imageFront(request.carDocument().imageFront())
                    .imageBack(request.carDocument().imageBack())
                    .expiryDate(Date.valueOf(request.carDocument().expiredDate()))
                    .type(request.carDocument().type())
                    .car(car)
                    .build());
        }

        carRepository.save(car);
    }

    @Override
    public CarDto getById(Long id) {
        return carRepository.findById(id)
                .map(carMapper::fromEntityToDto)
                .orElseThrow(() -> new com.base.exception.NotFoundException("Car not found", com.base.exception.ErrorCode.CAR_NOT_FOUND));
    }

    @Override
    public ResponseListDto<List<CarDto>> list(CarCriteria criteria, Pageable pageable) {
        Page<Car> page = carRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarDto>>builder()
                .content(carMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarDto>> autoComplete(CarCriteria criteria) {
        Pageable pageable = PageRequest.of(0, 10);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        Page<Car> page = carRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<CarDto>>builder()
                .content(carMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

}
