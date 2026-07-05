package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.administrativeArea.AdministrativeAreaDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.AdministrativeAreaMapper;
import com.base.model.AdministrativeArea;
import com.base.model.criteria.AdministrativeAreaCriteria;
import com.base.repository.AdministrativeAreaRepository;
import com.base.request.administrativeArea.CreateAdministrativeAreaRequest;
import com.base.request.administrativeArea.GetOrCreateAdministrativeAreaRequest;
import com.base.request.administrativeArea.UpdateAdministrativeAreaRequest;
import com.base.service.ABasicService;
import com.base.service.AdministrativeAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdministrativeAreaServiceImpl extends ABasicService implements AdministrativeAreaService {
    private final AdministrativeAreaRepository administrativeAreaRepository;
    private final AdministrativeAreaMapper administrativeAreaMapper;

    @Transactional
    @Override
    public AdministrativeAreaDto create(CreateAdministrativeAreaRequest request) {
        if (request.getPostalCode() != null && administrativeAreaRepository.findFirstByPostalCode(request.getPostalCode()).isPresent()) {
            throw new BadRequestException("Administrative area code already exists", ErrorCode.ADMINISTRATIVE_AREA_ERROR_EXISTED);
        }
        validateAdministrativeAreaHierarchy(request.getKind(), request.getParentId());
        AdministrativeArea administrativeArea = administrativeAreaMapper.fromCreateAdministrativeAreaRequestToEntity(request);

        if (request.getParentId() != null) {
            AdministrativeArea parent = administrativeAreaRepository.findById(request.getParentId())
                    .orElseThrow(() -> new NotFoundException("Administrative area not found", ErrorCode.ADMINISTRATIVE_AREA_ERROR_NOT_FOUND));
            administrativeArea.setParent(parent);
        }
        return administrativeAreaMapper.fromEntityToAdministrativeAreaDto(administrativeAreaRepository.save(administrativeArea));
    }

    @Transactional
    @Override
    public AdministrativeAreaDto update(UpdateAdministrativeAreaRequest request) {
        AdministrativeArea administrativeArea = administrativeAreaRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Administrative area not found", ErrorCode.ADMINISTRATIVE_AREA_ERROR_NOT_FOUND));

        if (request.getParentId() != null) {
            if (request.getParentId().equals(administrativeArea.getId())) {
                throw new BadRequestException("Administrative area cannot be its own parent", ErrorCode.ADMINISTRATIVE_AREA_ERROR_INVALID);
            }
        }

        validateAdministrativeAreaHierarchy(administrativeArea.getKind(), request.getParentId());

        administrativeAreaMapper.fromUpdateAdministrativeAreaRequestToEntity(request, administrativeArea);

        if (request.getParentId() != null) {
            AdministrativeArea parent = administrativeAreaRepository.findById(request.getParentId())
                    .orElseThrow(() -> new NotFoundException("Parent administrative area not found", ErrorCode.ADMINISTRATIVE_AREA_ERROR_NOT_FOUND));
            administrativeArea.setParent(parent);
        } else {
            administrativeArea.setParent(null);
        }

        return administrativeAreaMapper.fromEntityToAdministrativeAreaDto(administrativeAreaRepository.save(administrativeArea));
    }

    @Override
    public AdministrativeAreaDto getById(Long id) {
        return administrativeAreaRepository.findById(id)
                .map(administrativeAreaMapper::fromEntityToAdministrativeAreaDto)
                .orElseThrow(() -> new NotFoundException("Administrative area not found", ErrorCode.ADMINISTRATIVE_AREA_ERROR_NOT_FOUND));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        AdministrativeArea administrativeArea = administrativeAreaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Administrative area not found", ErrorCode.ADMINISTRATIVE_AREA_ERROR_NOT_FOUND));

        boolean hasChildren = administrativeAreaRepository.existsByParentId(id);
        if (hasChildren) {
            throw new BadRequestException(
                    "Cannot delete: This area has sub-administrative units. Please delete children first.",
                    ErrorCode.ADMINISTRATIVE_AREA_ERROR_HAS_CHILDREN
            );
        }

        administrativeAreaRepository.delete(administrativeArea);
    }

    @Override
    public ResponseListDto<List<AdministrativeAreaDto>> list(AdministrativeAreaCriteria criteria, Pageable pageable) {
        Page<AdministrativeArea> page = administrativeAreaRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<AdministrativeAreaDto>>builder()
                .content(administrativeAreaMapper.fromEntityToAdministrativeAreaDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<AdministrativeAreaDto>> autoComplete(AdministrativeAreaCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<AdministrativeArea> page = administrativeAreaRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<AdministrativeAreaDto>>builder()
                .content(administrativeAreaMapper.fromEntityToAdministrativeAreaDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Transactional
    @Override
    public AdministrativeAreaDto getOrCreate(GetOrCreateAdministrativeAreaRequest request) {
        if (request.getKind() == BaseConstant.ADMINISTRATIVE_AREA_KIND_PROVINCE) {
            if (request.getParentId() != null) {
                throw new BadRequestException(
                        "Province cannot have a parent administrative area",
                        ErrorCode.ADMINISTRATIVE_AREA_ERROR_INVALID);
            }

            return administrativeAreaRepository
                    .findFirstByNameAndKindAndParentIdIsNull(request.getName(), request.getKind())
                    .map(administrativeAreaMapper::fromEntityToAdministrativeAreaDto)
                    .orElseGet(() -> {
                        AdministrativeArea newArea = new AdministrativeArea();
                        newArea.setName(request.getName());
                        newArea.setKind(request.getKind());
                        return administrativeAreaMapper.fromEntityToAdministrativeAreaDto(
                                administrativeAreaRepository.save(newArea));
                    });
        }

        if (request.getParentId() == null) {
            throw new BadRequestException(
                    "Ward requires a parent Province",
                    ErrorCode.ADMINISTRATIVE_AREA_ERROR_INVALID);
        }

        AdministrativeArea parent = administrativeAreaRepository.findById(request.getParentId())
                .orElseThrow(() -> new NotFoundException(
                        "Parent administrative area not found",
                        ErrorCode.ADMINISTRATIVE_AREA_ERROR_NOT_FOUND));

        if (parent.getKind() != BaseConstant.ADMINISTRATIVE_AREA_KIND_PROVINCE) {
            throw new BadRequestException(
                    "Ward's parent must be a Province",
                    ErrorCode.ADMINISTRATIVE_AREA_ERROR_INVALID);
        }

        return administrativeAreaRepository
                .findFirstByNameAndKindAndParentId(request.getName(), request.getKind(), request.getParentId())
                .map(administrativeAreaMapper::fromEntityToAdministrativeAreaDto)
                .orElseGet(() -> {
                    AdministrativeArea newArea = new AdministrativeArea();
                    newArea.setName(request.getName());
                    newArea.setKind(request.getKind());
                    newArea.setParent(parent);
                    return administrativeAreaMapper.fromEntityToAdministrativeAreaDto(
                            administrativeAreaRepository.save(newArea));
                });
    }

    private void validateAdministrativeAreaHierarchy(Integer currentKind, Long parentId) {
        if (currentKind == BaseConstant.ADMINISTRATIVE_AREA_KIND_PROVINCE) {
            if (parentId != null) {
                throw new BadRequestException("Province cannot have a parent administrative area", ErrorCode.ADMINISTRATIVE_AREA_ERROR_INVALID);
            }
            return;
        }

        if (parentId == null) {
            throw new BadRequestException("This administrative area kind requires a parent administrative area", ErrorCode.ADMINISTRATIVE_AREA_ERROR_INVALID);
        }

        AdministrativeArea parent = administrativeAreaRepository.findById(parentId)
                .orElseThrow(() -> new NotFoundException("Parent administrative area not found", ErrorCode.ADMINISTRATIVE_AREA_ERROR_NOT_FOUND));

        if (currentKind == BaseConstant.ADMINISTRATIVE_AREA_KIND_WARD && parent.getKind() != BaseConstant.ADMINISTRATIVE_AREA_KIND_PROVINCE) {
            throw new BadRequestException("Ward's parent must be a Province", ErrorCode.ADMINISTRATIVE_AREA_ERROR_INVALID);
        }
    }
}
