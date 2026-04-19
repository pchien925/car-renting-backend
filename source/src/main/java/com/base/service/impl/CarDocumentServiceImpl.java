package com.base.service.impl;

import com.base.dto.ResponseListDto;
import com.base.dto.carDocument.CarDocumentDto;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarDocumentMapper;
import com.base.model.Car;
import com.base.model.CarDocument;
import com.base.model.criteria.CarDocumentCriteria;
import com.base.repository.CarDocumentRepository;
import com.base.repository.CarRepository;
import com.base.request.car.CreateCarDocumentRequest;
import com.base.request.car.UpdateCarDocumentRequest;
import com.base.service.ABasicService;
import com.base.service.CarDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarDocumentServiceImpl extends ABasicService implements CarDocumentService {

    private final CarDocumentRepository carDocumentRepository;
    private final CarDocumentMapper carDocumentMapper;
    private final CarRepository carRepository;

    @Override
    @Transactional
    public CarDocumentDto create(CreateCarDocumentRequest request) {
        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        CarDocument carDocument = carDocumentMapper.fromCreateRequestToEntity(request);
        carDocument.setCar(car);

        CarDocument saved = carDocumentRepository.save(carDocument);

        return carDocumentMapper.fromEntityToDto(saved);
    }

    @Override
    @Transactional
    public CarDocumentDto update(UpdateCarDocumentRequest request) {
        CarDocument carDocument = carDocumentRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car document not found", ErrorCode.ERROR_NOT_FOUND));

        carDocumentMapper.fromUpdateRequestToEntity(request, carDocument);
        CarDocument saved = carDocumentRepository.save(carDocument);

        return carDocumentMapper.fromEntityToDto(saved);
    }

    @Override
    public CarDocumentDto getById(Long id) {
        return carDocumentRepository.findById(id)
                .map(carDocumentMapper::fromEntityToDto)
                .orElseThrow(() -> new NotFoundException("Car document not found", ErrorCode.ERROR_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CarDocument carDocument = carDocumentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car document not found", ErrorCode.ERROR_NOT_FOUND));
        carDocumentRepository.delete(carDocument);
    }

    @Override
    public ResponseListDto<List<CarDocumentDto>> list(CarDocumentCriteria criteria, Pageable pageable) {
        Page<CarDocument> page = carDocumentRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarDocumentDto>>builder()
                .content(carDocumentMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}



