package com.base.service.impl;

import org.springframework.stereotype.Service;

import com.base.dto.car.CarBrandDto;
import com.base.model.CarBrand;
import com.base.repository.CarBrandRepository;
import com.base.request.file.UploadFileRequest;
import com.base.service.CarBrandService;
import com.base.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CarBrandServiceImpl implements CarBrandService{

    private final CarBrandRepository carBrandRepository;
    private final FileService fileService;
    
    @Override
    public void createCarBrand(CarBrandDto request) {
        CarBrand carBrand = new CarBrand();
        carBrand.setName(request.getName());
        String logoPath = fileService.storeFile(UploadFileRequest.builder()
                .type("LOGO")
                .file(request.getLogo())
                .build()).getFilePath();
        carBrand.setLogoUrl(logoPath);
        carBrandRepository.save(carBrand);
    }
    
}
