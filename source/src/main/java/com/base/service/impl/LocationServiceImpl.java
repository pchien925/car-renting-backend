package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.location.LocationDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.LocationMapper;
import com.base.model.Location;
import com.base.model.criteria.LocationCriteria;
import com.base.repository.LocationRepository;
import com.base.request.location.CreateLocationRequest;
import com.base.request.location.UpdateLocationRequest;
import com.base.service.ABasicService;
import com.base.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl extends ABasicService implements LocationService {
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;

    @Transactional
    @Override
    public LocationDto create(CreateLocationRequest request) {
        if (request.getPostalCode() != null && locationRepository.findFirstByPostalCode(request.getPostalCode()).isPresent()) {
            throw new BadRequestException("Location code already exists", ErrorCode.LOCATION_ERROR_EXISTED);
        }
        validateLocationHierarchy(request.getKind(), request.getParentId());
        Location location = locationMapper.fromCreateLocationRequestToEntity(request);

        if (request.getParentId() != null) {
            Location parent = locationRepository.findById(request.getParentId())
                    .orElseThrow(() -> new NotFoundException("Location not found", ErrorCode.LOCATION_ERROR_NOT_FOUND));
            location.setParent(parent);
        }
        return locationMapper.fromEntityToLocationDto(locationRepository.save(location));
    }

    @Transactional
    @Override
    public LocationDto update(UpdateLocationRequest request) {
        Location location = locationRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Location not found", ErrorCode.LOCATION_ERROR_NOT_FOUND));

        if (request.getParentId() != null) {
            if (request.getParentId().equals(location.getId())) {
                throw new BadRequestException("Location cannot be its own parent", ErrorCode.LOCATION_ERROR_INVALID);
            }
        }

        validateLocationHierarchy(location.getKind(), request.getParentId());

        locationMapper.fromUpdateLocationRequestToEntity(request, location);

        if (request.getParentId() != null) {
            Location parent = locationRepository.findById(request.getParentId())
                    .orElseThrow(() -> new NotFoundException("Parent location not found", ErrorCode.LOCATION_ERROR_NOT_FOUND));
            location.setParent(parent);
        } else {
            location.setParent(null);
        }

        return locationMapper.fromEntityToLocationDto(locationRepository.save(location));
    }

    @Override
    public LocationDto getById(Long id) {
        return locationRepository.findById(id)
                .map(locationMapper::fromEntityToLocationDto)
                .orElseThrow(() -> new NotFoundException("Location not found", ErrorCode.LOCATION_ERROR_NOT_FOUND));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Location not found", ErrorCode.LOCATION_ERROR_NOT_FOUND));

        locationRepository.delete(location);
    }

    @Override
    public ResponseListDto<List<LocationDto>> list(LocationCriteria criteria, Pageable pageable) {
        Page<Location> page = locationRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<LocationDto>>builder()
                .content(locationMapper.fromEntityToLocationDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<LocationDto>> autoComplete(LocationCriteria criteria) {
        Pageable pageable = PageRequest.of(0, 10);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<Location> page = locationRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<LocationDto>>builder()
                .content(locationMapper.fromEntityToLocationDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private void validateLocationHierarchy(Integer currentKind, Long parentId) {
        if (currentKind == BaseConstant.LOCATION_KIND_PROVINCE) {
            if (parentId != null) {
                throw new BadRequestException("Province cannot have a parent location", ErrorCode.LOCATION_ERROR_INVALID);
            }
            return;
        }

        if (parentId == null) {
            throw new BadRequestException("This location kind requires a parent location", ErrorCode.LOCATION_ERROR_INVALID);
        }

        Location parent = locationRepository.findById(parentId)
                .orElseThrow(() -> new NotFoundException("Parent location not found", ErrorCode.LOCATION_ERROR_NOT_FOUND));

        if (currentKind == BaseConstant.LOCATION_KIND_DISTRICT && parent.getKind() != BaseConstant.LOCATION_KIND_PROVINCE) {
            throw new BadRequestException("District's parent must be a Province", ErrorCode.LOCATION_ERROR_INVALID);
        }

        if (currentKind == BaseConstant.LOCATION_KIND_WARD && parent.getKind() != BaseConstant.LOCATION_KIND_DISTRICT) {
            throw new BadRequestException("Ward's parent must be a District", ErrorCode.LOCATION_ERROR_INVALID);
        }
    }
}
