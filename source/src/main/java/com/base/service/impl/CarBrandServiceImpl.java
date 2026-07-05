package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.carBrand.CarBrandDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarBrandMapper;
import org.springframework.stereotype.Service;

import com.base.model.CarBrand;
import com.base.model.criteria.CarBrandCriteria;
import com.base.repository.CarBrandRepository;
import com.base.repository.CarModelRepository;
import com.base.request.car.CreateCarBrandRequest;
import com.base.request.car.UpdateCarBrandRequest;
import com.base.service.ABasicService;
import com.base.service.CarBrandService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarBrandServiceImpl extends ABasicService implements CarBrandService {

    private final CarBrandRepository carBrandRepository;
    private final CarModelRepository carModelRepository;
    private final CarBrandMapper carBrandMapper;

    @Override
    @Transactional
    public CarBrandDto createCarBrand(CreateCarBrandRequest request) {
        CarBrand carBrand = carBrandMapper.fromCreateRequestToEntity(request);
        return carBrandMapper.fromEntityToDto(carBrandRepository.save(carBrand));
    }

    @Override
    @Transactional
    public CarBrandDto update(UpdateCarBrandRequest request) {
        CarBrand carBrand = carBrandRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car brand not found", ErrorCode.ERROR_NOT_FOUND));

        carBrandMapper.fromUpdateRequestToEntity(request, carBrand);
        return carBrandMapper.fromEntityToDto(carBrandRepository.save(carBrand));
    }

    @Override
    public CarBrandDto getById(Long id) {
        return carBrandRepository.findById(id)
                .map(carBrandMapper::fromEntityToDto)
                .orElseThrow(() -> new NotFoundException("Car brand not found", ErrorCode.ERROR_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CarBrand carBrand = carBrandRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car brand not found", ErrorCode.ERROR_NOT_FOUND));

        if (carModelRepository.existsByBrand_Id(id)) {
            throw new BadRequestException("Cannot delete car brand that has models", ErrorCode.ERROR_BAD_REQUEST);
        }

        carBrandRepository.delete(carBrand);
    }

    @Override
    public ResponseListDto<List<CarBrandDto>> list(CarBrandCriteria criteria, Pageable pageable) {
        Page<CarBrand> page = carBrandRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarBrandDto>>builder()
                .content(carBrandMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarBrandDto>> autoComplete(CarBrandCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<CarBrand> page = carBrandRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarBrandDto>>builder()
                .content(carBrandMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarBrandDto>> publicList(CarBrandCriteria criteria, Pageable pageable) {
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<CarBrand> page = carBrandRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarBrandDto>>builder()
                .content(carBrandMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
