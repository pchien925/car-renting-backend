package com.base.service.impl;

import com.base.repository.UserRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;

import org.springframework.stereotype.Service;

import com.base.constant.car.CarDocumentType;
import com.base.constant.car.CarFuelType;
import com.base.constant.car.CarTransmissionType;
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
import com.base.request.file.UploadFileRequest;
import com.base.service.CarService;
import com.base.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarServiceImpl implements CarService {

    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final CarFeatureRepository carFeatureRepository;
    private final CarModelRepository carModelRepository;
    private final FileService fileService;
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
                .transmissionType(CarTransmissionType.fromValue(request.transmission()))
                .fuelType(CarFuelType.fromValue(request.fuelType()))
                .carPricing(new ArrayList<>())
                .images(new ArrayList<>())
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
                .startDate(LocalDate.parse(request.pricing().startDate()))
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
                        .imageUrl(fileService.storeFile(UploadFileRequest.builder()
                                .type("IMAGE")
                                .file(imageRequest.image())
                                .build()).getFilePath())
                        .isThumbnail(imageRequest.isThumbnail())
                        .build();
                car.getImages().add(image);
            });
        }
        
        //Set car document
        String imageFrontUrl = fileService.storeFile(UploadFileRequest.builder()
                .type("IMAGE")
                .file(request.carDocument().imageFront())
                .build()).getFilePath();
        String imageBackUrl = fileService.storeFile(UploadFileRequest.builder()
                .type("IMAGE")
                .file(request.carDocument().imageBack())
                .build()).getFilePath();
        car.setCarDocument(CarDocument.builder()
                .imageFront(imageFrontUrl)
                .imageBack(imageBackUrl)
                .expiryDate(LocalDate.parse(request.carDocument().expiredDate()))
                .type(CarDocumentType.fromValue(request.carDocument().type()))
                .build());

        carRepository.save(car);
    }
    
}
