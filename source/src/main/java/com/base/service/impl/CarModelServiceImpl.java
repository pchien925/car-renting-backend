package com.base.service.impl;

import org.springframework.stereotype.Service;

import com.base.dto.car.CarModelDto;
import com.base.model.CarBrand;
import com.base.model.CarModel;
import com.base.repository.CarBrandRepository;
import com.base.request.car.CarModelCreateRequest;
import com.base.service.CarModelService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarModelServiceImpl implements CarModelService {

    private final CarBrandRepository carBrandRepository;

    @Override
    public void createCarModel(String brandId, CarModelCreateRequest request) {
        CarBrand carBrand = carBrandRepository.findById(Long.parseLong(brandId))
                .orElseThrow(() -> new RuntimeException("Car brand not found with id: " + brandId));

        for(CarModelDto dto : request.models()) {
            CarModel carModel = new CarModel();
            carModel.setName(dto.getName());
            carModel.setSeatCount(dto.getSeatCount());
            carModel.setBrand(carBrand);
            carBrand.getCarModels().add(carModel);
        }

        carBrandRepository.save(carBrand);
        
    }
}
