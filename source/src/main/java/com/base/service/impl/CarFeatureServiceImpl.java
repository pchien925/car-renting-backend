package com.base.service.impl;

import org.springframework.stereotype.Service;

import com.base.model.CarFeature;
import com.base.repository.CarFeatureRepository;
import com.base.request.car.CarFeatureCreateRequest;
import com.base.request.file.UploadFileRequest;
import com.base.service.CarFeatureService;
import com.base.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarFeatureServiceImpl implements CarFeatureService {

    private final CarFeatureRepository carFeatureRepository;
    private final FileService fileService;

    @Override
    public void createCarFeature(CarFeatureCreateRequest request) {

        String logoUrl = fileService.storeFile(UploadFileRequest.builder()
            .type("FEATURE")
            .file(request.logo())
            .build()).getFilePath();

        CarFeature carFeature = CarFeature.builder()
            .name(request.name())
            .description(request.description())
            .logoUrl(logoUrl)
            .build();

        carFeatureRepository.save(carFeature);
    }
    
}
