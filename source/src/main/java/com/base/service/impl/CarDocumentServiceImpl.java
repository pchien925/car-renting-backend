package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.dto.carDocument.CarDocumentDto;
import com.base.dto.carDocument.CarDocumentLogDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarDocumentMapper;
import com.base.mapper.CarMapper;
import com.base.model.Car;
import com.base.model.CarDocument;
import com.base.model.CarDocumentLog;
import com.base.model.User;
import com.base.model.criteria.CarDocumentCriteria;
import com.base.model.criteria.CarDocumentLogCriteria;
import com.base.repository.CarDocumentLogRepository;
import com.base.repository.CarDocumentRepository;
import com.base.repository.CarRepository;
import com.base.repository.UserRepository;
import com.base.request.car.CreateCarDocumentRequest;
import com.base.request.car.UpdateCarDocumentRequest;
import com.base.request.car.VerifyCarDocumentRequest;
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
    private final CarDocumentLogRepository carDocumentLogRepository;
    private final CarDocumentMapper carDocumentMapper;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final CarMapper carMapper;

    @Override
    @Transactional
    public CarDocumentDto create(CreateCarDocumentRequest request) {
        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        CarDocument carDocument = carDocumentMapper.fromCreateRequestToEntity(request);
        carDocument.setCar(car);
        carDocument.setState(BaseConstant.REGISTRATION_PENDING);

        CarDocument saved = carDocumentRepository.save(carDocument);

        createLog(saved, getCurrentSessionUser(), "Tạo document xe mới", carDocument.getState());

        return carDocumentMapper.fromEntityToDto(saved);
    }

    @Override
    @Transactional
    public CarDocumentDto update(UpdateCarDocumentRequest request) {
        CarDocument carDocument = carDocumentRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car document not found", ErrorCode.ERROR_NOT_FOUND));

        if (!BaseConstant.REGISTRATION_PENDING.equals(carDocument.getDocumentStatus())) {
        if (!BaseConstant.REGISTRATION_PENDING.equals(carDocument.getState())) {
            throw new BadRequestException("Only pending documents can be updated", ErrorCode.ERROR_BAD_REQUEST);
        }

        carDocumentMapper.fromUpdateRequestToEntity(request, carDocument);
        CarDocument saved = carDocumentRepository.save(carDocument);

        createLog(saved, getCurrentSessionUser(), "Cập nhật document xe", carDocument.getState());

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

    @Override
    public ResponseListDto<List<CarDto>> listCarsUnverified(Pageable pageable) {
        CarDocumentCriteria criteria = new CarDocumentCriteria();
        criteria.setState(BaseConstant.REGISTRATION_PENDING);

        Page<CarDocument> page = carDocumentRepository.findAll(criteria.getCriteria(), pageable);

        List<Car> cars = page.getContent().stream()
                .map(CarDocument::getCar)
                .distinct()
                .toList();

        return ResponseListDto.<List<CarDto>>builder()
                .content(carMapper.fromEntityToDtoList(cars))
                .totalElements((long) cars.size())
                .totalPages(1)
                .build();
    }

    @Override
    @Transactional
    public CarDocumentDto verify(VerifyCarDocumentRequest request) {
        CarDocument carDocument = carDocumentRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car document not found", ErrorCode.ERROR_NOT_FOUND));

        if (!BaseConstant.REGISTRATION_PENDING.equals(carDocument.getState())) {
            throw new BadRequestException("Only pending documents can be verified", ErrorCode.ERROR_BAD_REQUEST);
        }

        carDocument.setState(request.getState());
        CarDocument saved = carDocumentRepository.save(carDocument);

        String reason = request.getReason();
        if (BaseConstant.REGISTRATION_VERIFIED.equals(request.getState())) {
            if (reason == null || reason.trim().isEmpty()) {
                reason = "Xác thực document xe thành công";
            }
        }

        createLog(saved, getCurrentSessionUser(), reason, request.getState());

        return carDocumentMapper.fromEntityToDto(saved);
    }

    @Override
    public ResponseListDto<List<CarDocumentLogDto>> listLogs(CarDocumentLogCriteria criteria, Pageable pageable) {
        Page<CarDocumentLog> page = carDocumentLogRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarDocumentLogDto>>builder()
                .content(carDocumentMapper.fromEntityToLogDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private void createLog(CarDocument carDocument, User changeBy, String reason, Integer documentStatus) {
    private void createLog(CarDocument carDocument, User changeBy, String reason, Integer state) {
        CarDocumentLog log = new CarDocumentLog();
        log.setCarDocument(carDocument);
        log.setChangeBy(changeBy);
        log.setReason(reason);
        log.setState(state);
        carDocumentLogRepository.save(log);
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }
}



