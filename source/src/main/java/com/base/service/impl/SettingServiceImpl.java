package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.setting.SettingDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.SettingMapper;
import com.base.model.Setting;
import com.base.model.criteria.SettingCriteria;
import com.base.repository.SettingRepository;
import com.base.request.setting.CreateSettingRequest;
import com.base.request.setting.UpdateSettingRequest;
import com.base.service.ABasicService;
import com.base.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SettingServiceImpl extends ABasicService implements SettingService {
    private final SettingRepository settingRepository;
    private final SettingMapper settingMapper;

    @Transactional
    @Override
    public SettingDto create(CreateSettingRequest request) {
        if (settingRepository.findFirstByGroupNameAndKeyName(request.getGroupName(), request.getKeyName()).isPresent()) {
            throw new BadRequestException("Key name already exists", ErrorCode.SETTING_ERROR_EXISTED_ROLE_NAME_AND_KEY_NAME);
        }
        Setting setting = settingMapper.fromCreateSettingRequestToEntity(request);
        return settingMapper.fromEntityToSettingDto(settingRepository.save(setting));
    }

    @Transactional
    @Override
    public SettingDto update(UpdateSettingRequest request) {
        Setting setting = settingRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Setting not found", ErrorCode.SETTING_ERROR_NOT_FOUND));

        settingMapper.fromUpdateSettingRequestToEntity(request, setting);
        return settingMapper.fromEntityToSettingDto(settingRepository.save(setting));
    }

    @Override
    public SettingDto getById(Long id) {
        return settingRepository.findById(id)
                .map(settingMapper::fromEntityToSettingDto)
                .orElseThrow(() -> new NotFoundException("Setting not found", ErrorCode.SETTING_ERROR_NOT_FOUND));
    }

    @Override
    public SettingDto getByKey(String key) {
        return settingRepository.findFirstByKeyName(key)
                .map(settingMapper::fromEntityToSettingDto)
                .orElseThrow(() -> new NotFoundException("Setting key not found", ErrorCode.SETTING_ERROR_NOT_FOUND));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Setting setting = settingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Setting not found", ErrorCode.SETTING_ERROR_NOT_FOUND));

        if (Boolean.TRUE.equals(setting.getIsSystem())) {
            throw new BadRequestException("Cannot delete system setting", ErrorCode.SETTING_ERROR_CANNOT_DELETE_SYSTEM);
        }
        settingRepository.delete(setting);
    }

    @Override
    public ResponseListDto<List<SettingDto>> list(SettingCriteria criteria, Pageable pageable) {
        Page<Setting> page = settingRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<SettingDto>>builder()
                .content(settingMapper.fromEntityToSettingDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<SettingDto>> publicList(SettingCriteria criteria, Pageable pageable) {
            criteria.setGroupName(BaseConstant.SETTING_GROUP_NAME_RENTAL);

        Page<Setting> page = settingRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<SettingDto>>builder()
                .content(settingMapper.fromEntityToSettingDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
