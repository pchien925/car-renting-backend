package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.carModel.CarModelDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarModelMapper;
import com.base.model.CarBrand;
import com.base.model.CarModel;
import com.base.model.criteria.CarModelCriteria;
import com.base.repository.CarBrandRepository;
import com.base.repository.CarModelRepository;
import com.base.repository.CarRepository;
import com.base.request.car.CreateCarModelRequest;
import com.base.request.car.UpdateCarModelRequest;
import com.base.service.ABasicService;
import com.base.service.CarModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarModelServiceImpl extends ABasicService implements CarModelService {

    private final CarBrandRepository carBrandRepository;
    private final CarModelRepository carModelRepository;
    private final CarRepository carRepository;
    private final CarModelMapper carModelMapper;

    @Override
    @Transactional
    public CarModelDto create(CreateCarModelRequest request) {
        CarBrand brand = carBrandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new NotFoundException("Car brand not found", ErrorCode.ERROR_NOT_FOUND));

        CarModel carModel = carModelMapper.fromCreateRequestToEntity(request);
        carModel.setBrand(brand);

        return carModelMapper.fromEntityToDetailDto(carModelRepository.save(carModel));
    }

    @Override
    @Transactional
    public CarModelDto update(UpdateCarModelRequest request) {
        CarModel carModel = carModelRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car model not found", ErrorCode.CAR_MODEL_NOT_FOUND));

        CarBrand brand = carBrandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new NotFoundException("Car brand not found", ErrorCode.ERROR_NOT_FOUND));

        carModelMapper.fromUpdateRequestToEntity(request, carModel);
        carModel.setBrand(brand);
        return carModelMapper.fromEntityToDetailDto(carModelRepository.save(carModel));
    }

    @Override
    public CarModelDto getById(Long id) {
        return carModelRepository.findById(id)
                .map(carModelMapper::fromEntityToDetailDto)
                .orElseThrow(() -> new NotFoundException("Car model not found", ErrorCode.CAR_MODEL_NOT_FOUND));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CarModel carModel = carModelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car model not found", ErrorCode.CAR_MODEL_NOT_FOUND));

        if (carRepository.existsByModel_Id(id)) {
            throw new BadRequestException("Cannot delete car model that is in use", ErrorCode.ERROR_BAD_REQUEST);
        }

        carModelRepository.delete(carModel);
    }

    @Override
    public ResponseListDto<List<CarModelDto>> list(CarModelCriteria criteria, Pageable pageable) {
        Page<CarModel> page = carModelRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarModelDto>>builder()
                .content(carModelMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarModelDto>> autoComplete(CarModelCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<CarModel> page = carModelRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarModelDto>>builder()
                .content(carModelMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<CarModelDto>> publicList(CarModelCriteria criteria, Pageable pageable) {
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<CarModel> page = carModelRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarModelDto>>builder()
                .content(carModelMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
