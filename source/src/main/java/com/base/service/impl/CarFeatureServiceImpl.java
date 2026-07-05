package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.carFeature.CarFeatureDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarFeatureMapper;
import com.base.request.car.CreateCarFeatureRequest;
import org.springframework.stereotype.Service;

import com.base.model.CarFeature;
import com.base.model.criteria.CarFeatureCriteria;
import com.base.repository.CarRepository;
import com.base.repository.CarFeatureRepository;
import com.base.request.car.UpdateCarFeatureRequest;
import com.base.service.ABasicService;
import com.base.service.CarFeatureService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarFeatureServiceImpl extends ABasicService implements CarFeatureService {

    private final CarFeatureRepository carFeatureRepository;
    private final CarRepository carRepository;
    private final CarFeatureMapper carFeatureMapper;

    @Override
    @Transactional
    public CarFeatureDto create(CreateCarFeatureRequest request) {
        CarFeature carFeature = carFeatureMapper.fromCreateRequestToEntity(request);
        return carFeatureMapper.fromEntityToDto(carFeatureRepository.save(carFeature));
    }

    @Override
    @Transactional
    public CarFeatureDto update(UpdateCarFeatureRequest request) {
        CarFeature carFeature = carFeatureRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car feature not found", ErrorCode.FEATURE_ERROR_NOT_FOUND));

        carFeatureMapper.fromUpdateRequestToEntity(request, carFeature);
        return carFeatureMapper.fromEntityToDto(carFeatureRepository.save(carFeature));
    }

    @Override
    public CarFeatureDto getById(Long id) {
        return carFeatureRepository.findById(id)
                .map(carFeatureMapper::fromEntityToDto)
                .orElseThrow(() -> new NotFoundException("Car feature not found", ErrorCode.FEATURE_ERROR_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CarFeature carFeature = carFeatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car feature not found", ErrorCode.FEATURE_ERROR_NOT_FOUND));

        if (carRepository.existsByFeatures_Id(id)) {
            throw new BadRequestException("Cannot delete car feature that is in use", ErrorCode.ERROR_BAD_REQUEST);
        }

        carFeatureRepository.delete(carFeature);
    }

    @Override
    public ResponseListDto<List<CarFeatureDto>> list(CarFeatureCriteria criteria, Pageable pageable) {
        Page<CarFeature> page = carFeatureRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarFeatureDto>>builder()
                .content(carFeatureMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarFeatureDto>> autoComplete(CarFeatureCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<CarFeature> page = carFeatureRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarFeatureDto>>builder()
                .content(carFeatureMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarFeatureDto>> publicList(CarFeatureCriteria criteria, Pageable pageable) {
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<CarFeature> page = carFeatureRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarFeatureDto>>builder()
                .content(carFeatureMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
