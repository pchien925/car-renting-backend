package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.car.CarDto;
import com.base.dto.car.UnavailableDateDto;
import com.base.dto.carVerifyLog.CarVerifyLogDto;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CarDocumentMapper;
import com.base.mapper.CarMapper;
import com.base.mapper.CarImageMapper;
import com.base.mapper.CarPricingMapper;
import com.base.mapper.CarVerifyLogMapper;
import com.base.mapper.AddressMapper;
import com.base.model.Car;
import com.base.model.CarDocument;
import com.base.model.CarFeature;
import com.base.model.CarImage;
import com.base.model.CarPricing;
import com.base.model.CarVerifyLog;
import com.base.model.User;
import com.base.model.Address;
import com.base.model.Booking;
import com.base.model.CarCalendarException;
import com.base.model.criteria.CarCriteria;
import com.base.model.criteria.CarVerifyLogCriteria;
import com.base.repository.CarFeatureRepository;
import com.base.repository.CarModelRepository;
import com.base.repository.CarRepository;
import com.base.repository.CarVerifyLogRepository;
import com.base.repository.UserRepository;
import com.base.repository.AdministrativeAreaRepository;
import com.base.repository.BookingRepository;
import com.base.repository.CarCalendarExceptionRepository;
import com.base.request.car.*;
import com.base.request.car.CreateCarImageRequest;
import com.base.service.ABasicService;
import com.base.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.base.exception.BadRequestException;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarServiceImpl extends ABasicService implements CarService {
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final CarDocumentMapper carDocumentMapper;
    private final CarMapper carMapper;
    private final CarImageMapper carImageMapper;
    private final CarPricingMapper carPricingMapper;
    private final CarVerifyLogMapper carVerifyLogMapper;
    private final CarFeatureRepository carFeatureRepository;
    private final CarModelRepository carModelRepository;
    private final CarVerifyLogRepository carVerifyLogRepository;
    private final AddressMapper addressMapper;
    private final AdministrativeAreaRepository administrativeAreaRepository;
    private final BookingRepository bookingRepository;
    private final CarCalendarExceptionRepository carCalendarExceptionRepository;

    @Override
    @Transactional
    public CarDto create(CreateCarRequest request) {
        if (carRepository.existsByPlateNumber(request.getPlateNumber())) {
            throw new BadRequestException("Plate number already exists", ErrorCode.CAR_PLATE_NUMBER_EXISTED);
        }

        Car car = carMapper.fromCreateRequestToEntity(request);
        car.setState(BaseConstant.CAR_STATE_PENDING);
        car.setOwner(getCurrentSessionUser());
        car.setModel(carModelRepository.findById(request.getModelId())
                .orElseThrow(() -> new NotFoundException("Car model not found", ErrorCode.CAR_MODEL_NOT_FOUND)));

        // Handle address
        if (request.getAddress() != null) {
            Address address = addressMapper.fromCreateRequestToEntity(request.getAddress());
            if (request.getAddress().getWardId() != null) {
                address.setWard(administrativeAreaRepository.findById(request.getAddress().getWardId()).orElse(null));
            }
            if (request.getAddress().getProvinceId() != null) {
                address.setProvince(administrativeAreaRepository.findById(request.getAddress().getProvinceId()).orElse(null));
            }
            car.setAddress(address);
        }

        replaceFeatures(car, request.getFeatures());
        replaceImages(car, request.getImages());
        replacePricing(car, request.getPricing());
        replaceCarDocuments(car, request.getCarDocuments());

        Car saved = carRepository.save(car);
        createVerifyLog(saved, "Tạo xe mới", saved.getState());
        return carMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional
    public CarDto update(UpdateCarRequest request) {
        Car car = carRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        User currentUser = getCurrentSessionUser();
        if (!car.getOwner().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You are not the owner of this car", ErrorCode.ERROR_FORBIDDEN);
        }

        if (request.getPlateNumber() != null
                && carRepository.existsByPlateNumberAndIdNot(request.getPlateNumber(), request.getId())) {
            throw new BadRequestException("Plate number already exists", ErrorCode.CAR_PLATE_NUMBER_EXISTED);
        }

        carMapper.fromUpdateRequestToEntity(request, car);
        car.setState(BaseConstant.CAR_STATE_PENDING);

        if (request.getModelId() != null) {
            car.setModel(carModelRepository.findById(request.getModelId())
                    .orElseThrow(() -> new NotFoundException("Car model not found", ErrorCode.CAR_MODEL_NOT_FOUND)));
        }
        
        // Handle address
        if (request.getAddress() != null) {
            Address address = addressMapper.fromCreateRequestToEntity(request.getAddress());
            if (request.getAddress().getWardId() != null) {
                address.setWard(administrativeAreaRepository.findById(request.getAddress().getWardId()).orElse(null));
            }
            if (request.getAddress().getProvinceId() != null) {
                address.setProvince(administrativeAreaRepository.findById(request.getAddress().getProvinceId()).orElse(null));
            }
            car.setAddress(address);
        }
        
        if (request.getFeatures() != null) {
            replaceFeatures(car, request.getFeatures());
        }
        if (request.getImages() != null) {
            replaceImages(car, request.getImages());
        }
        if (request.getPricing() != null) {
            replacePricing(car, request.getPricing());
        }
        if (request.getCarDocuments() != null) {
            replaceCarDocuments(car, request.getCarDocuments());
        }

        Car saved = carRepository.save(car);
        createVerifyLog(saved, "Cập nhật thông tin xe", saved.getState());
        return carMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional
    public CarDto verify(VerifyCarRequest request) {
        Car car = carRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        if (!BaseConstant.CAR_STATE_VERIFIED.equals(request.getState())
                && !BaseConstant.CAR_STATE_REJECTED.equals(request.getState())) {
            throw new BadRequestException("State must be verified or rejected", ErrorCode.ERROR_BAD_REQUEST);
        }

        String reason = request.getReason();
        if (BaseConstant.CAR_STATE_VERIFIED.equals(request.getState())) {
            reason = "Xe đã được kiểm duyệt thành công";
        }

        car.setState(request.getState());
        Car saved = carRepository.save(car);

        createVerifyLog(saved, reason, request.getState());

        return carMapper.fromEntityToDetailDto(saved);
    }

    //no used
    @Override
    @Transactional
    public void delete(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        User currentUser = getCurrentSessionUser();
        boolean isOwner = car.getOwner() != null && car.getOwner().getId().equals(currentUser.getId());

        if (!isOwner && !isAdmin()) {
            throw new BadRequestException("You are not allowed to delete this car", ErrorCode.ERROR_FORBIDDEN);
        }

        Date nowUtc = new Date();
        boolean hasActiveBooking = bookingRepository.existsActiveBookingAfterDate(id, nowUtc, BaseConstant.BOOKING_STATE_CANCELLED);

        if (hasActiveBooking) {
            throw new BadRequestException("Cannot delete car with active bookings", ErrorCode.ERROR_BAD_REQUEST);
        }

        car.setStatus(BaseConstant.STATUS_DELETE);

        carRepository.save(car);
    }

    @Override
    @Transactional(readOnly = true)
    public CarDto getById(Long id) {
        return carRepository.findById(id)
                .map(carMapper::fromEntityToDetailDto)
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<CarDto>> list(CarCriteria criteria, Pageable pageable) {
        Page<Car> page = carRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarDto>>builder()
                .content(carMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<CarDto>> publicList(CarCriteria criteria, Pageable pageable) {
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        criteria.setState(BaseConstant.CAR_STATE_VERIFIED);

        Page<Car> page = carRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarDto>>builder()
                .content(carMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<CarDto>> myList(CarCriteria criteria, Pageable pageable) {
        criteria.setOwnerId(getCurrentSessionUser().getId());

        Page<Car> page = carRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarDto>>builder()
                .content(carMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<CarDto>> autoComplete(CarCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        Page<Car> page = carRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<CarDto>>builder()
                .content(carMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<CarVerifyLogDto>> listLogs(CarVerifyLogCriteria criteria, Pageable pageable) {
        Page<CarVerifyLog> page = carVerifyLogRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<CarVerifyLogDto>>builder()
                .content(carVerifyLogMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnavailableDateDto> getUnavailableDates(Long carId) {
        carRepository.findById(carId)
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        Date nowUtc = new Date();

        List<Booking> bookings = bookingRepository.findAll((root, query, cb) -> cb.and(
                cb.equal(root.get("car").get("id"), carId),
                cb.equal(root.get("status"), BaseConstant.STATUS_ACTIVE),
                cb.notEqual(root.get("state"), BaseConstant.BOOKING_STATE_CANCELLED),
                cb.greaterThanOrEqualTo(root.get("endDate"), nowUtc)
        ));

        List<CarCalendarException> calendarExceptions = carCalendarExceptionRepository.findAll((root, query, cb) -> cb.and(
                cb.equal(root.get("car").get("id"), carId),
                cb.equal(root.get("status"), BaseConstant.STATUS_ACTIVE),
                cb.greaterThanOrEqualTo(root.get("endDate"), nowUtc)
        ));

        List<UnavailableDateDto> fromBookings = bookings.stream()
                .map(booking -> UnavailableDateDto.builder()
                        .startDate(booking.getStartDate())
                        .endDate(booking.getEndDate())
                        .type(BaseConstant.UNAVAILABLE_TYPE_BOOKING)
                        .build())
                .collect(Collectors.toList());

        List<UnavailableDateDto> fromExceptions = calendarExceptions.stream()
                .map(exception -> UnavailableDateDto.builder()
                        .startDate(exception.getStartDate())
                        .endDate(exception.getEndDate())
                        .type(BaseConstant.UNAVAILABLE_TYPE_EXCEPTION)
                        .build())
                .collect(Collectors.toList());

        fromBookings.addAll(fromExceptions);
        return fromBookings;
    }

    private void replaceFeatures(Car car, List<Long> featureIds) {
        Set<Long> distinctIds = new LinkedHashSet<>(featureIds);
        List<CarFeature> features = carFeatureRepository.findAllById(distinctIds);
        if (features.size() != distinctIds.size()) {
            throw new BadRequestException("One or more features not found", ErrorCode.FEATURE_ERROR_NOT_FOUND);
        }
        car.getFeatures().clear();
        car.getFeatures().addAll(features);
    }

    private void replaceImages(Car car, List<CreateCarImageRequest> imageRequests) {
        car.getImages().clear();
        List<CarImage> images = carImageMapper.fromCreateRequestToEntityList(imageRequests);
        for (CarImage image : images) {
            image.setCar(car);
            car.getImages().add(image);
        }
    }

    private void replacePricing(Car car, CreateCarPricingForCarRequest pricingRequest) {
        car.getCarPricing().clear();
        CarPricing pricing = carPricingMapper.fromCreateForCarRequestToEntity(pricingRequest);
        pricing.setIsDefault(true);
        pricing.setCar(car);
        car.getCarPricing().add(pricing);
    }

    private void replaceCarDocuments(Car car, List<CreateCarDocumentRequest> documentRequests) {
        validateCarDocumentTypes(documentRequests);
        car.getCarDocuments().clear();
        for (CreateCarDocumentRequest documentRequest : documentRequests) {
            CarDocument carDocument = carDocumentMapper.fromCreateRequestToEntity(documentRequest);
            carDocument.setCar(car);
            car.getCarDocuments().add(carDocument);
        }
    }

    private void validateCarDocumentTypes(List<CreateCarDocumentRequest> documentRequests) {
        if (documentRequests == null || documentRequests.size() != 2) {
            throw new BadRequestException("Car must contain exactly 2 documents", ErrorCode.ERROR_BAD_REQUEST);
        }

        Set<Integer> types = documentRequests.stream()
                .map(CreateCarDocumentRequest::getType)
                .collect(Collectors.toSet());

        if (!types.contains(BaseConstant.CAR_DOCUMENT_TYPE_REGISTRATION)
                || !types.contains(BaseConstant.CAR_DOCUMENT_TYPE_INSPECTION)
                || types.size() != 2) {
            throw new BadRequestException("Car documents must include registration and inspection", ErrorCode.ERROR_BAD_REQUEST);
        }
    }

    private void createVerifyLog(Car car, String reason, Integer state) {
        CarVerifyLog carVerifyLog = new CarVerifyLog();
        carVerifyLog.setCar(car);
        carVerifyLog.setState(state);
        carVerifyLog.setReason(reason);
        carVerifyLog.setChangeBy(getCurrentSessionUser());
        carVerifyLogRepository.save(carVerifyLog);
    }


    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }

}
